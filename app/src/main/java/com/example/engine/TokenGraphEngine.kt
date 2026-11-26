package com.example.engine

import com.example.model.GraphEdge
import com.example.model.GraphVertex
import com.example.model.MathGraph
import com.example.model.Permutation
import com.example.model.TokenAutomorphismClass
import com.example.model.TokenAutomorphismEntry
import com.example.model.TokenGraphAnalysis
import java.util.ArrayDeque
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Exact construction and automorphism classification engine for k-Token Graphs F_k(G).
 *
 * V(F_k(G)) = { A ⊆ V(G) : |A| = k }
 * A ~ B  ⟺  A △ B = {a, b} with ab ∈ E(G)
 */
object TokenGraphEngine {

    const val MAX_TOKEN_VERTICES = 35

    fun binomial(n: Int, k: Int): Int {
        if (k < 0 || k > n) return 0
        val kk = minOf(k, n - k)
        var res = 1L
        for (i in 1..kk) {
            res = res * (n - kk + i) / i
            if (res > 1_000_000L) return Int.MAX_VALUE
        }
        return res.toInt()
    }

    /**
     * Builds F_k(G) and classifies every automorphism in Aut(F_k(G)) into:
     *  - INDUCED: ι(φ) for some φ ∈ Aut(G)
     *  - COMPLEMENT_INDUCED: c ∘ ι(φ) when n = 2k
     *  - NON_INDUCED: exotic symmetries not coming from Aut(G) or c (e.g. F_2(C_4) ≅ K_{2,4})
     */
    fun analyzeTokenGraph(baseGraph: MathGraph, k: Int): TokenGraphAnalysis? {
        val n = baseGraph.order
        if (k < 1 || k >= n) return null
        if (binomial(n, k) > MAX_TOKEN_VERTICES) return null

        val sortedBaseVerts = baseGraph.vertices.sortedBy { it.id }
        val baseIds = sortedBaseVerts.map { it.id }
        val baseLabels = sortedBaseVerts.associate { it.id to it.label }

        // 1. Generate all k-subsets of V(G)
        val subsets = mutableListOf<Set<Int>>()
        fun generateSubsets(startIdx: Int, current: MutableList<Int>) {
            if (current.size == k) {
                subsets.add(current.toSet())
                return
            }
            for (i in startIdx until baseIds.size) {
                current.add(baseIds[i])
                generateSubsets(i + 1, current)
                current.removeAt(current.lastIndex)
            }
        }
        generateSubsets(0, mutableListOf())

        val subsetToTokenId = subsets.withIndex().associate { it.value to it.index }

        // 2. Build edges via symmetric difference A △ B = {a, b} with ab ∈ E(G)
        val tokenEdges = mutableSetOf<GraphEdge>()
        for (i in subsets.indices) {
            val a = subsets[i]
            for (j in i + 1 until subsets.size) {
                val b = subsets[j]
                val symDiff = symmetricDifference(a, b)
                if (symDiff.size == 2) {
                    val iter = symDiff.iterator()
                    val u = iter.next()
                    val v = iter.next()
                    if (baseGraph.hasEdge(u, v)) {
                        tokenEdges.add(GraphEdge.of(i, j))
                    }
                }
            }
        }

        // 3. Compute clean geometric coordinates for F_k(G)
        val coords = layoutTokenGraph(subsets.size, tokenEdges)

        val tokenVertices = subsets.mapIndexed { idx, subset ->
            val label = subset.sorted().joinToString("") { baseLabels[it] ?: "${it + 1}" }
            val (x, y) = coords[idx]
            GraphVertex(
                id = idx,
                label = label,
                x = x,
                y = y,
                tokenSubset = subset
            )
        }

        val tokenGraph = MathGraph(
            id = "fk_${baseGraph.id}_$k",
            name = "$k-Token Graph of ${baseGraph.name}",
            symbol = "F${subscriptDigit(k)}(${baseGraph.symbol})",
            description = "Token graph with ${tokenVertices.size} configurations of $k tokens on ${baseGraph.symbol}.",
            vertices = tokenVertices,
            edges = tokenEdges
        )

        // 4. Compute Aut(G), Aut(F_k(G)), and invariants of G
        val baseInvariants = AutomorphismEngine.computeInvariants(baseGraph)
        val baseGroup = AutomorphismEngine.computeAutomorphismGroup(baseGraph)
        val tokenGroup = AutomorphismEngine.computeAutomorphismGroup(tokenGraph)

        // 5. Compute induced map ι : Aut(G) -> Aut(F_k(G))
        val inducedMap = LinkedHashMap<Permutation, Permutation>()
        for (phi in baseGroup.automorphisms) {
            val inducedMapping = LinkedHashMap<Int, Int>(subsets.size)
            for ((tokenId, subset) in subsets.withIndex()) {
                val mappedSubset = subset.map { phi.apply(it) }.toSet()
                val targetTokenId = subsetToTokenId.getValue(mappedSubset)
                inducedMapping[tokenId] = targetTokenId
            }
            inducedMap[Permutation(inducedMapping)] = phi
        }

        // 6. Compute complement automorphism c(A) = V(G) \ A when n = 2k
        val hasComplement = (n == 2 * k)
        val allBaseIdSet = baseIds.toSet()
        val complementPerm: Permutation? = if (hasComplement) {
            val compMapping = LinkedHashMap<Int, Int>(subsets.size)
            for ((tokenId, subset) in subsets.withIndex()) {
                val compSubset = allBaseIdSet - subset
                compMapping[tokenId] = subsetToTokenId.getValue(compSubset)
            }
            Permutation(compMapping)
        } else null

        // Precompute c ∘ ι(φ) map
        val compInducedMap = LinkedHashMap<Permutation, Permutation>()
        if (complementPerm != null) {
            for ((indPerm, basePhi) in inducedMap) {
                val composed = complementPerm compose indPerm
                if (composed !in inducedMap) {
                    compInducedMap[composed] = basePhi
                }
            }
        }

        // 7. Classify every automorphism in Aut(F_k(G))
        val entries = tokenGroup.automorphisms.mapIndexed { idx, perm ->
            when {
                perm in inducedMap -> TokenAutomorphismEntry(
                    index = idx,
                    permutation = perm,
                    classification = TokenAutomorphismClass.INDUCED,
                    sourceBaseAutomorphism = inducedMap[perm],
                    usesComplement = false
                )
                perm in compInducedMap -> TokenAutomorphismEntry(
                    index = idx,
                    permutation = perm,
                    classification = TokenAutomorphismClass.COMPLEMENT_INDUCED,
                    sourceBaseAutomorphism = compInducedMap[perm],
                    usesComplement = true
                )
                else -> TokenAutomorphismEntry(
                    index = idx,
                    permutation = perm,
                    classification = TokenAutomorphismClass.NON_INDUCED,
                    sourceBaseAutomorphism = null,
                    usesComplement = false
                )
            }
        }

        val inducedSubgroupOrder = inducedMap.size
        val expectedMinimalOrder = inducedMap.size + compInducedMap.size
        val nonInducedCount = entries.count { it.classification == TokenAutomorphismClass.NON_INDUCED }

        val theoremSummary = buildTheoremSummary(
            baseGraph = baseGraph,
            k = k,
            baseInvariants = baseInvariants,
            hasComplement = hasComplement,
            expectedMinimalOrder = expectedMinimalOrder,
            actualOrder = tokenGroup.groupOrder,
            truncated = tokenGroup.truncated,
            nonInducedCount = nonInducedCount
        )

        return TokenGraphAnalysis(
            baseGraph = baseGraph,
            k = k,
            tokenGraph = tokenGraph,
            baseGroup = baseGroup,
            tokenGroup = tokenGroup,
            hasComplementAutomorphism = hasComplement,
            complementPermutation = complementPerm,
            inducedSubgroupOrder = inducedSubgroupOrder,
            expectedMinimalOrder = expectedMinimalOrder,
            entries = entries,
            nonInducedCount = nonInducedCount,
            baseInvariants = baseInvariants,
            theoremSummary = theoremSummary
        )
    }

    private fun buildTheoremSummary(
        baseGraph: MathGraph,
        k: Int,
        baseInvariants: com.example.model.GraphInvariants,
        hasComplement: Boolean,
        expectedMinimalOrder: Int,
        actualOrder: Int,
        truncated: Boolean,
        nonInducedCount: Int
    ): String {
        val n = baseGraph.order
        val fSymbol = "F${subscriptDigit(k)}(${baseGraph.symbol})"
        val minDesc = if (hasComplement && n >= 4) {
            "Aut(${baseGraph.symbol}) × ℤ₂ (order $expectedMinimalOrder, including complement c)"
        } else {
            "ι(Aut(${baseGraph.symbol})) (order $expectedMinimalOrder)"
        }

        return when {
            nonInducedCount > 0 || (truncated && actualOrder > expectedMinimalOrder) -> {
                val reasons = mutableListOf<String>()
                if (baseInvariants.hasInducedC4) reasons.add("induced C₄")
                if (baseInvariants.hasInducedDiamond) reasons.add("induced diamond (K₄−e)")
                if (baseInvariants.separatingTwinPairs.isNotEmpty()) reasons.add("separating twins")
                val reasonText = if (reasons.isNotEmpty()) {
                    "Structural obstruction detected in ${baseGraph.symbol}: ${reasons.joinToString(", ")}."
                } else {
                    "Extra symmetries arise outside $minDesc."
                }
                "Equality BREAKS! |Aut($fSymbol)| = ${if (truncated) "≥ $actualOrder" else "$actualOrder"} > $expectedMinimalOrder ($nonInducedCount non-induced). $reasonText"
            }
            baseInvariants.isConnected && !baseInvariants.hasInducedC4 && !baseInvariants.hasInducedDiamond -> {
                "Guaranteed by Fabila-Monroy & Trujillo-Negrete: ${baseGraph.symbol} is connected with no induced C₄ or diamond, forcing Aut($fSymbol) ≅ $minDesc."
            }
            else -> {
                "Equality holds here: every automorphism of $fSymbol belongs to $minDesc, even though ${baseGraph.symbol} contains a C₄ or diamond obstruction."
            }
        }
    }

    private fun symmetricDifference(a: Set<Int>, b: Set<Int>): Set<Int> {
        val res = mutableSetOf<Int>()
        for (x in a) if (x !in b) res.add(x)
        for (y in b) if (y !in a) res.add(y)
        return res
    }

    /**
     * Lays out F_k(G) cleanly:
     *  - If bipartite with <= 16 vertices (e.g., F_2(C_4) ≅ K_{2,4}!), places the two color classes
     *    in crisp horizontal tiers (smaller class on top, larger class below) for instant clarity.
     *  - Otherwise uses deterministic Fruchterman-Reingold spring relaxation from a degree-ordered ring.
     */
    private fun layoutTokenGraph(n: Int, edges: Set<GraphEdge>): List<Pair<Float, Float>> {
        if (n == 0) return emptyList()
        if (n == 1) return listOf(0.5f to 0.5f)

        val adj = Array(n) { mutableListOf<Int>() }
        for (e in edges) {
            adj[e.u].add(e.v)
            adj[e.v].add(e.u)
        }

        // Check if bipartite & connected with nice small tiers
        if (n <= 12) {
            val partition = tryBipartitePartition(n, adj)
            if (partition != null) {
                val (p0, p1) = partition
                if (p0.isNotEmpty() && p1.isNotEmpty()) {
                    // For K_{2,4} (F_2(C_4)), put size-2 partition (diagonals {13, 24}) at top & bottom or top tier
                    val (top, bottom) = if (p0.size <= p1.size) p0 to p1 else p1 to p0
                    if (top.size == 2 && bottom.size == 4) {
                        // Exact iconic symmetric diamond-bipartite layout from the notes: 13 top, 12-23-34-14 middle, 24 bottom!
                        val result = Array(n) { 0.5f to 0.5f }
                        result[top[0]] = 0.50f to 0.16f
                        result[top[1]] = 0.50f to 0.84f
                        val xs = listOf(0.14f, 0.38f, 0.62f, 0.86f)
                        bottom.forEachIndexed { idx, v ->
                            result[v] = xs[idx] to 0.50f
                        }
                        return result.toList()
                    } else if (top.size <= 5 && bottom.size <= 6) {
                        val result = Array(n) { 0.5f to 0.5f }
                        placeRow(result, top, y = 0.24f)
                        placeRow(result, bottom, y = 0.76f)
                        return result.toList()
                    }
                }
            }
        }

        // Deterministic circular initial placement ordered by degree, then spring-relaxed
        val ordered = (0 until n).sortedByDescending { adj[it].size }
        val px = FloatArray(n)
        val py = FloatArray(n)
        ordered.forEachIndexed { rank, v ->
            val angle = -PI / 2.0 + 2.0 * PI * rank / n
            val r = if (n > 8 && rank % 2 == 0) 0.36f else 0.28f
            px[v] = 0.5f + r * cos(angle).toFloat()
            py[v] = 0.5f + r * sin(angle).toFloat()
        }

        // Fruchterman-Reingold spring relaxation
        val area = 0.72f * 0.72f
        val kOpt = sqrt(area / n.toFloat())
        val dx = FloatArray(n)
        val dy = FloatArray(n)
        val iterations = 80
        var temp = 0.10f

        repeat(iterations) {
            dx.fill(0f)
            dy.fill(0f)

            // Repulsive forces
            for (i in 0 until n) {
                for (j in i + 1 until n) {
                    val vx = px[i] - px[j]
                    val vy = py[i] - py[j]
                    val dist = max(0.001f, sqrt(vx * vx + vy * vy))
                    val force = (kOpt * kOpt) / dist
                    val fx = (vx / dist) * force
                    val fy = (vy / dist) * force
                    dx[i] += fx
                    dy[i] += fy
                    dx[j] -= fx
                    dy[j] -= fy
                }
            }

            // Attractive forces along edges
            for (e in edges) {
                val vx = px[e.u] - px[e.v]
                val vy = py[e.u] - py[e.v]
                val dist = max(0.001f, sqrt(vx * vx + vy * vy))
                val force = (dist * dist) / kOpt
                val fx = (vx / dist) * force
                val fy = (vy / dist) * force
                dx[e.u] -= fx
                dy[e.u] -= fy
                dx[e.v] += fx
                dy[e.v] += fy
            }

            // Gentle centering gravity
            for (i in 0 until n) {
                dx[i] += (0.5f - px[i]) * 0.08f
                dy[i] += (0.5f - py[i]) * 0.08f
            }

            // Apply capped displacements
            for (i in 0 until n) {
                val disp = max(0.0001f, sqrt(dx[i] * dx[i] + dy[i] * dy[i]))
                val step = minOf(disp, temp)
                px[i] += (dx[i] / disp) * step
                py[i] += (dy[i] / disp) * step
            }
            temp *= 0.94f
        }

        // Normalize into [0.14, 0.86] bounding box cleanly
        val minX = px.minOrNull() ?: 0f
        val maxX = px.maxOrNull() ?: 1f
        val minY = py.minOrNull() ?: 0f
        val maxY = py.maxOrNull() ?: 1f
        val spanX = max(0.001f, maxX - minX)
        val spanY = max(0.001f, maxY - minY)

        return (0 until n).map { i ->
            val nx = 0.14f + 0.72f * ((px[i] - minX) / spanX)
            val ny = 0.15f + 0.70f * ((py[i] - minY) / spanY)
            nx to ny
        }
    }

    private fun placeRow(result: Array<Pair<Float, Float>>, verts: List<Int>, y: Float) {
        if (verts.size == 1) {
            result[verts[0]] = 0.50f to y
            return
        }
        val margin = 0.14f
        val span = 1f - 2f * margin
        verts.forEachIndexed { idx, v ->
            val x = margin + span * idx / (verts.size - 1).toFloat()
            result[v] = x to y
        }
    }

    private fun tryBipartitePartition(n: Int, adj: Array<MutableList<Int>>): Pair<List<Int>, List<Int>>? {
        val color = IntArray(n) { -1 }
        for (start in 0 until n) {
            if (color[start] != -1) continue
            color[start] = 0
            val queue = ArrayDeque<Int>()
            queue.add(start)
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                for (nb in adj[curr]) {
                    if (color[nb] == -1) {
                        color[nb] = 1 - color[curr]
                        queue.add(nb)
                    } else if (color[nb] == color[curr]) {
                        return null
                    }
                }
            }
        }
        val p0 = (0 until n).filter { color[it] == 0 }
        val p1 = (0 until n).filter { color[it] == 1 }
        return p0 to p1
    }

    fun subscriptDigit(k: Int): String {
        val subs = mapOf(
            '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄',
            '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉'
        )
        return k.toString().map { subs[it] ?: it }.joinToString("")
    }
}
