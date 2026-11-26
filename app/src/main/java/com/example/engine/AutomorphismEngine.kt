package com.example.engine

import com.example.model.AutomorphismGroupInfo
import com.example.model.GraphEdge
import com.example.model.GraphInvariants
import com.example.model.MathGraph
import com.example.model.Permutation
import java.util.ArrayDeque

/**
 * Exact graph-theoretic engine for computing Aut(G), orbits, stabilizers, group structure,
 * and structural invariants (including induced C4, induced diamond, and separating twins).
 */
object AutomorphismEngine {

    const val DEFAULT_MAX_AUTOMORPHISMS = 240

    /**
     * Computes all automorphisms of [graph] up to [maxLimit] using 1-WL color refinement
     * and constrained backtracking.
     */
    fun computeAutomorphismGroup(
        graph: MathGraph,
        maxLimit: Int = DEFAULT_MAX_AUTOMORPHISMS
    ): AutomorphismGroupInfo {
        val verts = graph.vertices
        val n = verts.size
        if (n == 0) {
            return AutomorphismGroupInfo(
                automorphisms = listOf(Permutation(emptyMap())),
                truncated = false,
                groupName = "{id}",
                isAbelian = true,
                orbits = emptyList(),
                isVertexTransitive = true,
                isEdgeTransitive = true,
                orderDistribution = mapOf(1 to 1),
                centerSize = 1
            )
        }

        val idList = verts.map { it.id }
        val idToIndex = idList.withIndex().associate { it.value to it.index }
        val adj = Array(n) { BooleanArray(n) }
        val adjLists = Array(n) { mutableListOf<Int>() }
        for (edge in graph.edges) {
            val u = idToIndex[edge.u] ?: continue
            val v = idToIndex[edge.v] ?: continue
            adj[u][v] = true
            adj[v][u] = true
            adjLists[u].add(v)
            adjLists[v].add(u)
        }

        // 1-WL Color Refinement (Weisfeiler-Leman) to dramatically narrow candidate images
        val colors = refineColors(n, adjLists)

        // Order search vertices: smallest color class first, then highest degree
        val classSizes = IntArray(n)
        for (c in colors) classSizes[c]++
        val searchOrder = (0 until n).sortedWith(
            compareBy<Int> { classSizes[colors[it]] }
                .thenByDescending { adjLists[it].size }
                .thenBy { it }
        ).toIntArray()

        // Precompute candidates for each search position
        val candidatesByColor = (0 until n).groupBy { colors[it] }

        val mapping = IntArray(n) { -1 }
        val used = BooleanArray(n)
        val found = mutableListOf<Permutation>()
        var truncated = false

        fun backtrack(pos: Int) {
            if (found.size >= maxLimit) {
                truncated = true
                return
            }
            if (pos == n) {
                val permMap = LinkedHashMap<Int, Int>(n)
                for (i in 0 until n) {
                    permMap[idList[i]] = idList[mapping[i]]
                }
                found.add(Permutation(permMap))
                return
            }

            val v = searchOrder[pos]
            val cands = candidatesByColor[colors[v]] ?: emptyList()
            for (target in cands) {
                if (used[target]) continue
                var valid = true
                for (prevPos in 0 until pos) {
                    val prevV = searchOrder[prevPos]
                    val prevTarget = mapping[prevV]
                    if (adj[v][prevV] != adj[target][prevTarget]) {
                        valid = false
                        break
                    }
                }
                if (valid) {
                    mapping[v] = target
                    used[target] = true
                    backtrack(pos + 1)
                    used[target] = false
                    mapping[v] = -1
                    if (truncated) return
                }
            }
        }

        backtrack(0)

        val labelLookup = verts.associate { it.id to it.label }
        val sortedPerms = found.sortedWith(
            compareBy<Permutation> { !it.isIdentity }
                .thenBy { it.order() }
                .thenBy { it.toCycleNotation { id -> labelLookup[id] ?: id.toString() } }
        )

        val orbits = computeOrbits(idList, sortedPerms)
        val isVertexTransitive = orbits.size <= 1
        val isEdgeTransitive = checkEdgeTransitivity(graph.edges, sortedPerms)
        val orderDist = sortedPerms.groupingBy { it.order() }.eachCount().toSortedMap()

        val (isAbelian, centerSize) = if (sortedPerms.size <= 120) {
            analyzeCommutativity(sortedPerms)
        } else {
            val quickAbelian = checkQuickAbelian(sortedPerms)
            quickAbelian to if (quickAbelian) sortedPerms.size else 1
        }

        val groupName = identifyGroupName(
            order = sortedPerms.size,
            truncated = truncated,
            isAbelian = isAbelian,
            orderDist = orderDist,
            centerSize = centerSize
        )

        return AutomorphismGroupInfo(
            automorphisms = sortedPerms,
            truncated = truncated,
            groupName = groupName,
            isAbelian = isAbelian,
            orbits = orbits,
            isVertexTransitive = isVertexTransitive,
            isEdgeTransitive = isEdgeTransitive,
            orderDistribution = orderDist,
            centerSize = centerSize
        )
    }

    private fun refineColors(n: Int, adjLists: Array<MutableList<Int>>): IntArray {
        var colors = IntArray(n) { adjLists[it].size }
        // Re-index initial colors 0..k-1
        colors = compressColors(colors)
        repeat(n) {
            val signatures = Array(n) { v ->
                val neighborColors = adjLists[v].map { colors[it] }.sorted()
                colors[v] to neighborColors
            }
            val unique = signatures.distinct()
            val map = unique.withIndex().associate { it.value to it.index }
            val next = IntArray(n) { map.getValue(signatures[it]) }
            if (next.contentEquals(colors)) return colors
            colors = next
        }
        return colors
    }

    private fun compressColors(raw: IntArray): IntArray {
        val sortedUnique = raw.distinct().sorted()
        val map = sortedUnique.withIndex().associate { it.value to it.index }
        return IntArray(raw.size) { map.getValue(raw[it]) }
    }

    private fun computeOrbits(ids: List<Int>, perms: List<Permutation>): List<Set<Int>> {
        val remaining = ids.toMutableSet()
        val orbits = mutableListOf<Set<Int>>()
        for (id in ids) {
            if (id !in remaining) continue
            val orbit = mutableSetOf<Int>()
            for (p in perms) {
                orbit.add(p.apply(id))
            }
            remaining.removeAll(orbit)
            orbits.add(orbit.toSortedSet())
        }
        return orbits.sortedByDescending { it.size }
    }

    private fun checkEdgeTransitivity(edges: Set<GraphEdge>, perms: List<Permutation>): Boolean {
        if (edges.size <= 1) return true
        val first = edges.first()
        val reachable = mutableSetOf<GraphEdge>()
        for (p in perms) {
            reachable.add(GraphEdge.of(p.apply(first.u), p.apply(first.v)))
        }
        return reachable.size == edges.size
    }

    private fun analyzeCommutativity(perms: List<Permutation>): Pair<Boolean, Int> {
        var allCommute = true
        var centerCount = 0
        for (i in perms.indices) {
            var inCenter = true
            val a = perms[i]
            for (j in perms.indices) {
                val b = perms[j]
                if ((a compose b) != (b compose a)) {
                    inCenter = false
                    allCommute = false
                    break
                }
            }
            if (inCenter) centerCount++
        }
        return allCommute to centerCount
    }

    private fun checkQuickAbelian(perms: List<Permutation>): Boolean {
        val sample = perms.take(24)
        for (i in sample.indices) {
            for (j in i + 1 until sample.size) {
                if ((sample[i] compose sample[j]) != (sample[j] compose sample[i])) return false
            }
        }
        return true
    }

    private fun identifyGroupName(
        order: Int,
        truncated: Boolean,
        isAbelian: Boolean,
        orderDist: Map<Int, Int>,
        centerSize: Int
    ): String {
        if (truncated) return "Order ≥ $order"
        return when (order) {
            1 -> "{id} (Trivial)"
            2 -> "ℤ₂"
            3 -> "ℤ₃"
            4 -> if (orderDist[4] == 2) "ℤ₄" else "ℤ₂ × ℤ₂ (V₄)"
            5 -> "ℤ₅"
            6 -> if (isAbelian) "ℤ₆" else "S₃ ≅ D₃"
            7 -> "ℤ₇"
            8 -> when {
                isAbelian && orderDist[8] == 4 -> "ℤ₈"
                isAbelian && orderDist[4] == 4 -> "ℤ₄ × ℤ₂"
                isAbelian -> "ℤ₂³"
                orderDist[2] == 5 && orderDist[4] == 2 -> "D₄"
                orderDist[2] == 1 && orderDist[4] == 6 -> "Q₈"
                else -> "Order 8 (non-abelian)"
            }
            10 -> if (isAbelian) "ℤ₁₀" else "D₅"
            12 -> when {
                isAbelian && (orderDist[12] ?: 0) > 0 -> "ℤ₁₂"
                isAbelian -> "ℤ₆ × ℤ₂"
                centerSize == 2 && orderDist[2] == 7 -> "D₆ ≅ S₂ × S₃"
                orderDist[3] == 8 && orderDist[2] == 3 -> "A₄"
                else -> "Order 12"
            }
            14 -> if (isAbelian) "ℤ₁₄" else "D₇"
            16 -> when {
                !isAbelian && centerSize == 4 && orderDist[2] == 11 -> "D₄ × ℤ₂"
                !isAbelian && centerSize == 2 && orderDist[2] == 9 -> "D₈"
                isAbelian -> "Abelian (16)"
                else -> "Order 16"
            }
            20 -> if (!isAbelian && orderDist[2] == 11) "D₁₀" else "Order 20"
            24 -> when {
                !isAbelian && centerSize == 1 && orderDist[2] == 9 && orderDist[3] == 8 && orderDist[4] == 6 -> "S₄"
                !isAbelian && centerSize == 2 && orderDist[2] == 13 -> "D₁₂"
                else -> "Order 24"
            }
            48 -> when {
                !isAbelian && centerSize == 2 && orderDist[2] == 19 && orderDist[3] == 8 && orderDist[4] == 12 && orderDist[6] == 8 ->
                    "S₂ × S₄ (≅ B₃)"
                else -> "Order 48"
            }
            120 -> when {
                !isAbelian && centerSize == 1 && orderDist[5] == 24 && orderDist[4] == 30 -> "S₅"
                else -> "Order 120"
            }
            else -> if (isAbelian) "Abelian ($order)" else "Group of order $order"
        }
    }

    /**
     * Computes structural invariants and Fabila-Monroy / Trujillo-Negrete obstructions.
     */
    fun computeInvariants(graph: MathGraph): GraphInvariants {
        val ids = graph.vertices.map { it.id }
        val n = ids.size
        if (n == 0) {
            return GraphInvariants(
                order = 0,
                size = 0,
                degreeSequence = emptyList(),
                minDegree = 0,
                maxDegree = 0,
                componentCount = 0,
                isConnected = true,
                diameter = null,
                girth = null,
                isBipartite = true,
                isRegular = true,
                hasInducedC4 = false,
                hasInducedDiamond = false,
                twinPairs = emptyList(),
                separatingTwinPairs = emptyList()
            )
        }

        val adjMap = graph.adjacencyMap()
        val degSeq = ids.map { adjMap[it]?.size ?: 0 }.sortedDescending()
        val minDeg = degSeq.last()
        val maxDeg = degSeq.first()
        val components = countComponents(ids, adjMap, excluded = emptySet())
        val isConnected = components <= 1
        val diameter = if (isConnected && n >= 2) computeDiameter(ids, adjMap) else if (n == 1) 0 else null
        val girth = computeGirth(ids, adjMap)
        val isBipartite = checkBipartite(ids, adjMap)
        val (hasInducedC4, hasInducedDiamond) = detect4VertexObstructions(ids, adjMap)

        val twins = mutableListOf<Pair<Int, Int>>()
        val sepTwins = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until n) {
            for (j in i + 1 until n) {
                val u = ids[i]
                val v = ids[j]
                val nu = adjMap[u].orEmpty()
                val nv = adjMap[v].orEmpty()
                // Open-neighborhood twins: N(u) == N(v) (non-adjacent twins as in Fabila-Monroy notes)
                if (nu == nv && nu.isNotEmpty()) {
                    twins.add(u to v)
                    val remaining = ids.filter { it != u && it != v }
                    if (remaining.isNotEmpty()) {
                        val afterComps = countComponents(remaining, adjMap, excluded = setOf(u, v))
                        if (afterComps > components) {
                            sepTwins.add(u to v)
                        }
                    }
                }
            }
        }

        return GraphInvariants(
            order = n,
            size = graph.size,
            degreeSequence = degSeq,
            minDegree = minDeg,
            maxDegree = maxDeg,
            componentCount = components,
            isConnected = isConnected,
            diameter = diameter,
            girth = girth,
            isBipartite = isBipartite,
            isRegular = minDeg == maxDeg,
            hasInducedC4 = hasInducedC4,
            hasInducedDiamond = hasInducedDiamond,
            twinPairs = twins,
            separatingTwinPairs = sepTwins
        )
    }

    private fun countComponents(
        ids: List<Int>,
        adjMap: Map<Int, Set<Int>>,
        excluded: Set<Int>
    ): Int {
        val visited = mutableSetOf<Int>()
        var count = 0
        for (start in ids) {
            if (start in excluded || start in visited) continue
            count++
            val queue = ArrayDeque<Int>()
            queue.add(start)
            visited.add(start)
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                for (nb in adjMap[curr].orEmpty()) {
                    if (nb !in excluded && nb !in visited) {
                        visited.add(nb)
                        queue.add(nb)
                    }
                }
            }
        }
        return count
    }

    private fun computeDiameter(ids: List<Int>, adjMap: Map<Int, Set<Int>>): Int {
        var maxDist = 0
        for (start in ids) {
            val dist = mutableMapOf(start to 0)
            val queue = ArrayDeque<Int>()
            queue.add(start)
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val d = dist.getValue(curr)
                if (d > maxDist) maxDist = d
                for (nb in adjMap[curr].orEmpty()) {
                    if (nb !in dist) {
                        dist[nb] = d + 1
                        queue.add(nb)
                    }
                }
            }
        }
        return maxDist
    }

    private fun computeGirth(ids: List<Int>, adjMap: Map<Int, Set<Int>>): Int? {
        var best = Int.MAX_VALUE
        for (start in ids) {
            val dist = mutableMapOf(start to 0)
            val parent = mutableMapOf<Int, Int>()
            val queue = ArrayDeque<Int>()
            queue.add(start)
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val d = dist.getValue(curr)
                for (nb in adjMap[curr].orEmpty()) {
                    if (nb !in dist) {
                        dist[nb] = d + 1
                        parent[nb] = curr
                        queue.add(nb)
                    } else if (parent[curr] != nb) {
                        val cycleLen = d + dist.getValue(nb) + 1
                        if (cycleLen < best) best = cycleLen
                    }
                }
            }
        }
        return if (best == Int.MAX_VALUE) null else best
    }

    private fun checkBipartite(ids: List<Int>, adjMap: Map<Int, Set<Int>>): Boolean {
        val color = mutableMapOf<Int, Int>()
        for (start in ids) {
            if (start in color) continue
            color[start] = 0
            val queue = ArrayDeque<Int>()
            queue.add(start)
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val c = color.getValue(curr)
                for (nb in adjMap[curr].orEmpty()) {
                    val existing = color[nb]
                    if (existing == null) {
                        color[nb] = 1 - c
                        queue.add(nb)
                    } else if (existing == c) {
                        return false
                    }
                }
            }
        }
        return true
    }

    /**
     * Checks all 4-vertex subsets for induced C4 (4 edges, all deg 2) and induced diamond (5 edges).
     */
    private fun detect4VertexObstructions(
        ids: List<Int>,
        adjMap: Map<Int, Set<Int>>
    ): Pair<Boolean, Boolean> {
        var hasC4 = false
        var hasDiamond = false
        val n = ids.size
        if (n < 4) return false to false

        for (a in 0 until n) {
            val va = ids[a]
            val na = adjMap[va].orEmpty()
            for (b in a + 1 until n) {
                val vb = ids[b]
                val nb = adjMap[vb].orEmpty()
                val ab = vb in na
                for (c in b + 1 until n) {
                    val vc = ids[c]
                    val nc = adjMap[vc].orEmpty()
                    val ac = vc in na
                    val bc = vc in nb
                    for (d in c + 1 until n) {
                        val vd = ids[d]
                        val ad = vd in na
                        val bd = vd in nb
                        val cd = vd in nc

                        val eCount = (if (ab) 1 else 0) + (if (ac) 1 else 0) + (if (ad) 1 else 0) +
                            (if (bc) 1 else 0) + (if (bd) 1 else 0) + (if (cd) 1 else 0)
                        if (eCount == 5) {
                            hasDiamond = true
                        } else if (eCount == 4) {
                            val da = (if (ab) 1 else 0) + (if (ac) 1 else 0) + (if (ad) 1 else 0)
                            val db = (if (ab) 1 else 0) + (if (bc) 1 else 0) + (if (bd) 1 else 0)
                            val dc = (if (ac) 1 else 0) + (if (bc) 1 else 0) + (if (cd) 1 else 0)
                            val dd = (if (ad) 1 else 0) + (if (bd) 1 else 0) + (if (cd) 1 else 0)
                            if (da == 2 && db == 2 && dc == 2 && dd == 2) {
                                hasC4 = true
                            }
                        }
                        if (hasC4 && hasDiamond) return true to true
                    }
                }
            }
        }
        return hasC4 to hasDiamond
    }

    /**
     * Computes shortest-path distance d(u, v) in [graph], or null if unreachable.
     */
    fun shortestPathDistance(graph: MathGraph, startId: Int, targetId: Int): Int? {
        if (startId == targetId) return 0
        val adjMap = graph.adjacencyMap()
        val dist = mutableMapOf(startId to 0)
        val queue = ArrayDeque<Int>()
        queue.add(startId)
        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            val d = dist.getValue(curr)
            for (nb in adjMap[curr].orEmpty()) {
                if (nb == targetId) return d + 1
                if (nb !in dist) {
                    dist[nb] = d + 1
                    queue.add(nb)
                }
            }
        }
        return null
    }
}
