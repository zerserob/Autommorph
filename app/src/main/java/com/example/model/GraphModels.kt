package com.example.model

/**
 * A vertex in an undirected simple graph G = (V, E).
 * Coordinates [x], [y] are normalized in [0f, 1f] for resolution-independent canvas rendering.
 */
data class GraphVertex(
    val id: Int,
    val label: String,
    val x: Float,
    val y: Float,
    val tokenSubset: Set<Int>? = null
)

/**
 * An undirected edge {u, v} with canonical ordering u < v.
 */
data class GraphEdge(val u: Int, val v: Int) {
    init {
        require(u != v) { "Simple graphs do not allow loops" }
    }

    companion object {
        fun of(a: Int, b: Int): GraphEdge = if (a < b) GraphEdge(a, b) else GraphEdge(b, a)
    }
}

/**
 * Undirected simple graph G = (V, E) with display metadata.
 */
data class MathGraph(
    val id: String,
    val name: String,
    val symbol: String,
    val description: String,
    val vertices: List<GraphVertex>,
    val edges: Set<GraphEdge>
) {
    val order: Int get() = vertices.size
    val size: Int get() = edges.size

    fun adjacencyMap(): Map<Int, Set<Int>> {
        val map = vertices.associate { it.id to mutableSetOf<Int>() }
        for (edge in edges) {
            map[edge.u]?.add(edge.v)
            map[edge.v]?.add(edge.u)
        }
        return map
    }

    fun hasEdge(a: Int, b: Int): Boolean {
        if (a == b) return false
        return GraphEdge.of(a, b) in edges
    }

    fun degree(vertexId: Int): Int = edges.count { it.u == vertexId || it.v == vertexId }

    fun neighbors(vertexId: Int): Set<Int> {
        val result = mutableSetOf<Int>()
        for (e in edges) {
            if (e.u == vertexId) result.add(e.v)
            else if (e.v == vertexId) result.add(e.u)
        }
        return result
    }

    fun vertexById(id: Int): GraphVertex? = vertices.firstOrNull { it.id == id }
}

/**
 * A bijection φ : V(G) -> V(G) represented by mapping each vertex id to its image vertex id.
 */
data class Permutation(
    val mapping: Map<Int, Int>
) {
    val isIdentity: Boolean get() = mapping.all { (k, v) -> k == v }

    fun apply(v: Int): Int = mapping[v] ?: v

    /**
     * Composition (this ∘ other)(v) = this(other(v)).
     */
    infix fun compose(other: Permutation): Permutation {
        val composed = mapping.keys.associateWith { v -> this.apply(other.apply(v)) }
        return Permutation(composed)
    }

    fun inverse(): Permutation {
        val inv = mapping.entries.associate { (k, v) -> v to k }
        return Permutation(inv)
    }

    fun fixedPoints(): Set<Int> = mapping.filter { (k, v) -> k == v }.keys

    /**
     * Disjoint cycles of length >= 2, sorted by smallest element.
     */
    fun disjointCycles(): List<List<Int>> {
        val visited = mutableSetOf<Int>()
        val cycles = mutableListOf<List<Int>>()
        for (start in mapping.keys.sorted()) {
            if (start in visited) continue
            val cycle = mutableListOf<Int>()
            var curr = start
            while (curr !in visited) {
                visited.add(curr)
                cycle.add(curr)
                curr = apply(curr)
            }
            if (cycle.size >= 2) {
                cycles.add(cycle)
            }
        }
        return cycles
    }

    /**
     * Order of the permutation = lcm of its disjoint cycle lengths.
     */
    fun order(): Int {
        val cycles = disjointCycles()
        if (cycles.isEmpty()) return 1
        return cycles.map { it.size }.reduce { acc, len -> lcm(acc, len) }
    }

    fun toCycleNotation(labelForId: (Int) -> String = { (it + 1).toString() }): String {
        val cycles = disjointCycles()
        if (cycles.isEmpty()) return "id"
        return cycles.joinToString("") { cycle ->
            "(" + cycle.joinToString(" ") { labelForId(it) } + ")"
        }
    }

    companion object {
        fun identity(ids: Collection<Int>): Permutation = Permutation(ids.associateWith { it })

        private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
        private fun lcm(a: Int, b: Int): Int = (a / gcd(a, b)) * b
    }
}

/**
 * Full algebraic summary of Aut(G).
 */
data class AutomorphismGroupInfo(
    val automorphisms: List<Permutation>,
    val truncated: Boolean,
    val groupName: String,
    val isAbelian: Boolean,
    val orbits: List<Set<Int>>,
    val isVertexTransitive: Boolean,
    val isEdgeTransitive: Boolean,
    val orderDistribution: Map<Int, Int>,
    val centerSize: Int
) {
    val groupOrder: Int get() = automorphisms.size

    fun orbitOf(vertexId: Int): Set<Int> =
        orbits.firstOrNull { vertexId in it } ?: setOf(vertexId)

    fun orbitIndexOf(vertexId: Int): Int =
        orbits.indexOfFirst { vertexId in it }.coerceAtLeast(0)

    fun stabilizerOf(vertexId: Int): List<Permutation> =
        automorphisms.filter { it.apply(vertexId) == vertexId }
}

/**
 * Structural invariants & Fabila-Monroy / Trujillo-Negrete obstructions of G.
 */
data class GraphInvariants(
    val order: Int,
    val size: Int,
    val degreeSequence: List<Int>,
    val minDegree: Int,
    val maxDegree: Int,
    val componentCount: Int,
    val isConnected: Boolean,
    val diameter: Int?, // null if disconnected or |V| == 0
    val girth: Int?,    // null if acyclic
    val isBipartite: Boolean,
    val isRegular: Boolean,
    val hasInducedC4: Boolean,
    val hasInducedDiamond: Boolean,
    val twinPairs: List<Pair<Int, Int>>,
    val separatingTwinPairs: List<Pair<Int, Int>>
)

enum class TokenAutomorphismClass {
    INDUCED,
    COMPLEMENT_INDUCED,
    NON_INDUCED
}

data class TokenAutomorphismEntry(
    val index: Int,
    val permutation: Permutation,
    val classification: TokenAutomorphismClass,
    val sourceBaseAutomorphism: Permutation? = null,
    val usesComplement: Boolean = false
)

/**
 * Complete analysis comparing Aut(G), ι(Aut(G)), complement c, and Aut(F_k(G)).
 */
data class TokenGraphAnalysis(
    val baseGraph: MathGraph,
    val k: Int,
    val tokenGraph: MathGraph,
    val baseGroup: AutomorphismGroupInfo,
    val tokenGroup: AutomorphismGroupInfo,
    val hasComplementAutomorphism: Boolean,
    val complementPermutation: Permutation?,
    val inducedSubgroupOrder: Int,
    val expectedMinimalOrder: Int,
    val entries: List<TokenAutomorphismEntry>,
    val nonInducedCount: Int,
    val baseInvariants: GraphInvariants,
    val theoremSummary: String
)
