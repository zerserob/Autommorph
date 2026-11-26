package com.example.model

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Curated library of canonical graphs featured in Graph Theory and Token Graph research
 * (including C_4 counterexample, paths, cycles, diamond obstruction, stars, wheels, fans,
 * complete bipartite twins, Q_3 hypercube, asymmetric tree, and Petersen graph).
 */
object PresetGraphs {

    val all: List<MathGraph> by lazy {
        listOf(
            cycle4(),
            diamond(),
            cycle5(),
            path4(),
            complete4(),
            bipartiteK23(),
            bipartiteK24(),
            star5(),
            wheel5(),
            fan4(),
            houseGraph(),
            cycle6(),
            asymmetricTree7(),
            cubeQ3(),
            petersen()
        )
    }

    fun byId(id: String): MathGraph = all.firstOrNull { it.id == id } ?: cycle4()

    private fun regularPolygonVertices(
        n: Int,
        radius: Float = 0.34f,
        startAngleDeg: Double = -90.0
    ): List<GraphVertex> {
        return (0 until n).map { i ->
            val angle = Math.toRadians(startAngleDeg + (360.0 * i / n))
            GraphVertex(
                id = i,
                label = "${i + 1}",
                x = 0.5f + radius * cos(angle).toFloat(),
                y = 0.5f + radius * sin(angle).toFloat()
            )
        }
    }

    fun cycle4(): MathGraph {
        val verts = listOf(
            GraphVertex(0, "1", 0.24f, 0.24f),
            GraphVertex(1, "2", 0.76f, 0.24f),
            GraphVertex(2, "3", 0.76f, 0.76f),
            GraphVertex(3, "4", 0.24f, 0.76f)
        )
        val edges = setOf(
            GraphEdge.of(0, 1),
            GraphEdge.of(1, 2),
            GraphEdge.of(2, 3),
            GraphEdge.of(3, 0)
        )
        return MathGraph(
            id = "c4",
            name = "4-Cycle",
            symbol = "C₄",
            description = "Dihedral symmetry D₄ (order 8). Famous counterexample where F₂(C₄) ≅ K₂,₄ has 48 automorphisms instead of 16.",
            vertices = verts,
            edges = edges
        )
    }

    fun diamond(): MathGraph {
        val verts = listOf(
            GraphVertex(0, "1", 0.50f, 0.16f),
            GraphVertex(1, "2", 0.80f, 0.50f),
            GraphVertex(2, "3", 0.50f, 0.84f),
            GraphVertex(3, "4", 0.20f, 0.50f)
        )
        val edges = setOf(
            GraphEdge.of(0, 1),
            GraphEdge.of(1, 2),
            GraphEdge.of(2, 3),
            GraphEdge.of(3, 0),
            GraphEdge.of(1, 3)
        )
        return MathGraph(
            id = "diamond",
            name = "Diamond",
            symbol = "K₄−e",
            description = "Two triangles sharing an edge. Key obstruction alongside C₄ in the Fabila-Monroy & Trujillo-Negrete theorem.",
            vertices = verts,
            edges = edges
        )
    }

    fun cycle5(): MathGraph {
        val verts = regularPolygonVertices(5, radius = 0.35f)
        val edges = (0 until 5).map { GraphEdge.of(it, (it + 1) % 5) }.toSet()
        return MathGraph(
            id = "c5",
            name = "5-Cycle",
            symbol = "C₅",
            description = "Pentagon with dihedral group D₅ (order 10). Free of induced C₄ and diamonds, so Aut(F₂(C₅)) ≅ D₅.",
            vertices = verts,
            edges = edges
        )
    }

    fun cycle6(): MathGraph {
        val verts = regularPolygonVertices(6, radius = 0.35f)
        val edges = (0 until 6).map { GraphEdge.of(it, (it + 1) % 6) }.toSet()
        return MathGraph(
            id = "c6",
            name = "6-Cycle",
            symbol = "C₆",
            description = "Hexagon with dihedral group D₆ (order 12). Bipartite, vertex- and edge-transitive.",
            vertices = verts,
            edges = edges
        )
    }

    fun path4(): MathGraph {
        val verts = listOf(
            GraphVertex(0, "1", 0.14f, 0.50f),
            GraphVertex(1, "2", 0.38f, 0.50f),
            GraphVertex(2, "3", 0.62f, 0.50f),
            GraphVertex(3, "4", 0.86f, 0.50f)
        )
        val edges = setOf(GraphEdge.of(0, 1), GraphEdge.of(1, 2), GraphEdge.of(2, 3))
        return MathGraph(
            id = "p4",
            name = "4-Path",
            symbol = "P₄",
            description = "Self-complementary path on 4 vertices. Aut(P₄) ≅ ℤ₂, and for k = 2, Aut(F₂(P₄)) ≅ ℤ₂ × ℤ₂ (includes complement c).",
            vertices = verts,
            edges = edges
        )
    }

    fun complete4(): MathGraph {
        val verts = listOf(
            GraphVertex(0, "1", 0.24f, 0.24f),
            GraphVertex(1, "2", 0.76f, 0.24f),
            GraphVertex(2, "3", 0.76f, 0.76f),
            GraphVertex(3, "4", 0.24f, 0.76f)
        )
        val edges = mutableSetOf<GraphEdge>()
        for (i in 0 until 4) for (j in i + 1 until 4) edges.add(GraphEdge.of(i, j))
        return MathGraph(
            id = "k4",
            name = "Complete K₄",
            symbol = "K₄",
            description = "Every pair of vertices is adjacent; Aut(K₄) ≅ S₄ (order 24). Its token graph Fₖ(Kₙ) is the Johnson graph J(n, k).",
            vertices = verts,
            edges = edges
        )
    }

    fun bipartiteK23(): MathGraph {
        val verts = listOf(
            GraphVertex(0, "1", 0.34f, 0.22f),
            GraphVertex(1, "2", 0.66f, 0.22f),
            GraphVertex(2, "3", 0.20f, 0.78f),
            GraphVertex(3, "4", 0.50f, 0.78f),
            GraphVertex(4, "5", 0.80f, 0.78f)
        )
        val edges = mutableSetOf<GraphEdge>()
        for (a in 0..1) for (b in 2..4) edges.add(GraphEdge.of(a, b))
        return MathGraph(
            id = "k23",
            name = "Bipartite K₂,₃",
            symbol = "K₂,₃",
            description = "Has separating twins {1, 2} with N(1) = N(2) = {3, 4, 5}. Aut(K₂,₃) ≅ S₂ × S₃ (order 12).",
            vertices = verts,
            edges = edges
        )
    }

    fun bipartiteK24(): MathGraph {
        val verts = listOf(
            GraphVertex(0, "1", 0.34f, 0.20f),
            GraphVertex(1, "2", 0.66f, 0.20f),
            GraphVertex(2, "3", 0.14f, 0.80f),
            GraphVertex(3, "4", 0.38f, 0.80f),
            GraphVertex(4, "5", 0.62f, 0.80f),
            GraphVertex(5, "6", 0.86f, 0.80f)
        )
        val edges = mutableSetOf<GraphEdge>()
        for (a in 0..1) for (b in 2..5) edges.add(GraphEdge.of(a, b))
        return MathGraph(
            id = "k24",
            name = "Bipartite K₂,₄",
            symbol = "K₂,₄",
            description = "Isomorphic to the 2-token graph F₂(C₄). Aut(K₂,₄) ≅ S₂ × S₄ has exact order 2 · 4! = 48.",
            vertices = verts,
            edges = edges
        )
    }

    fun star5(): MathGraph {
        val center = GraphVertex(0, "1", 0.50f, 0.50f)
        val leaves = (0 until 4).map { i ->
            val angle = Math.toRadians(-45.0 + 90.0 * i)
            GraphVertex(
                id = i + 1,
                label = "${i + 2}",
                x = 0.50f + 0.34f * cos(angle).toFloat(),
                y = 0.50f + 0.34f * sin(angle).toFloat()
            )
        }
        val edges = (1..4).map { GraphEdge.of(0, it) }.toSet()
        return MathGraph(
            id = "s5",
            name = "Star S₅",
            symbol = "K₁,₄",
            description = "Center vertex is fixed by every automorphism; 4 leaves permute freely giving Aut(S₅) ≅ S₄ (order 24).",
            vertices = listOf(center) + leaves,
            edges = edges
        )
    }

    fun wheel5(): MathGraph {
        val hub = GraphVertex(0, "1", 0.50f, 0.50f)
        val rim = (0 until 4).map { i ->
            val angle = Math.toRadians(-45.0 + 90.0 * i)
            GraphVertex(
                id = i + 1,
                label = "${i + 2}",
                x = 0.50f + 0.35f * cos(angle).toFloat(),
                y = 0.50f + 0.35f * sin(angle).toFloat()
            )
        }
        val edges = mutableSetOf<GraphEdge>()
        for (i in 1..4) {
            edges.add(GraphEdge.of(0, i))
            edges.add(GraphEdge.of(i, if (i == 4) 1 else i + 1))
        }
        return MathGraph(
            id = "w5",
            name = "Wheel W₅",
            symbol = "W₅",
            description = "Hub joined to a 4-cycle rim. Ibarra–Rivera proved Aut(F₂(Wₙ)) ≅ Aut(Wₙ) for order ≥ 5; k ≥ 3 remains open!",
            vertices = listOf(hub) + rim,
            edges = edges
        )
    }

    fun fan4(): MathGraph {
        val apex = GraphVertex(0, "1", 0.50f, 0.22f)
        val base = listOf(
            GraphVertex(1, "2", 0.14f, 0.76f),
            GraphVertex(2, "3", 0.38f, 0.76f),
            GraphVertex(3, "4", 0.62f, 0.76f),
            GraphVertex(4, "5", 0.86f, 0.76f)
        )
        val edges = setOf(
            GraphEdge.of(0, 1), GraphEdge.of(0, 2), GraphEdge.of(0, 3), GraphEdge.of(0, 4),
            GraphEdge.of(1, 2), GraphEdge.of(2, 3), GraphEdge.of(3, 4)
        )
        return MathGraph(
            id = "fan4",
            name = "Fan F₁,₄",
            symbol = "F₁,₄",
            description = "Apex joined to path P₄. Has reflection symmetry ℤ₂; studied in Ibarra–Rivera for k = 2.",
            vertices = listOf(apex) + base,
            edges = edges
        )
    }

    fun houseGraph(): MathGraph {
        val verts = listOf(
            GraphVertex(0, "1", 0.50f, 0.16f),
            GraphVertex(1, "2", 0.24f, 0.44f),
            GraphVertex(2, "3", 0.76f, 0.44f),
            GraphVertex(3, "4", 0.76f, 0.82f),
            GraphVertex(4, "5", 0.24f, 0.82f)
        )
        val edges = setOf(
            GraphEdge.of(0, 1), GraphEdge.of(0, 2),
            GraphEdge.of(1, 2), GraphEdge.of(2, 3),
            GraphEdge.of(3, 4), GraphEdge.of(4, 1)
        )
        return MathGraph(
            id = "house",
            name = "House",
            symbol = "House",
            description = "Triangle roof atop a C₄ base. Contains an induced C₄; bilateral symmetry Aut(G) ≅ ℤ₂.",
            vertices = verts,
            edges = edges
        )
    }

    fun asymmetricTree7(): MathGraph {
        // Smallest asymmetric (rigid) tree: 7 vertices with paths of lengths 1, 2, 3 from a degree-3 root.
        val verts = listOf(
            GraphVertex(0, "1", 0.38f, 0.50f), // root (deg 3)
            GraphVertex(1, "2", 0.38f, 0.20f), // arm length 1
            GraphVertex(2, "3", 0.18f, 0.68f), // arm length 2 (step 1)
            GraphVertex(3, "4", 0.12f, 0.86f), // arm length 2 (step 2)
            GraphVertex(4, "5", 0.58f, 0.50f), // arm length 3 (step 1)
            GraphVertex(5, "6", 0.74f, 0.50f), // arm length 3 (step 2)
            GraphVertex(6, "7", 0.90f, 0.50f)  // arm length 3 (step 3)
        )
        val edges = setOf(
            GraphEdge.of(0, 1),
            GraphEdge.of(0, 2), GraphEdge.of(2, 3),
            GraphEdge.of(0, 4), GraphEdge.of(4, 5), GraphEdge.of(5, 6)
        )
        return MathGraph(
            id = "rigid_tree",
            name = "Asymmetric Tree",
            symbol = "T₇",
            description = "Smallest non-trivial asymmetric (rigid) tree! Every vertex has a unique structural role, so Aut(T₇) = {id}.",
            vertices = verts,
            edges = edges
        )
    }

    fun cubeQ3(): MathGraph {
        val verts = listOf(
            // Outer square
            GraphVertex(0, "1", 0.18f, 0.18f),
            GraphVertex(1, "2", 0.82f, 0.18f),
            GraphVertex(2, "3", 0.82f, 0.82f),
            GraphVertex(3, "4", 0.18f, 0.82f),
            // Inner square
            GraphVertex(4, "5", 0.35f, 0.35f),
            GraphVertex(5, "6", 0.65f, 0.35f),
            GraphVertex(6, "7", 0.65f, 0.65f),
            GraphVertex(7, "8", 0.35f, 0.65f)
        )
        val edges = setOf(
            GraphEdge.of(0, 1), GraphEdge.of(1, 2), GraphEdge.of(2, 3), GraphEdge.of(3, 0),
            GraphEdge.of(4, 5), GraphEdge.of(5, 6), GraphEdge.of(6, 7), GraphEdge.of(7, 4),
            GraphEdge.of(0, 4), GraphEdge.of(1, 5), GraphEdge.of(2, 6), GraphEdge.of(3, 7)
        )
        return MathGraph(
            id = "q3",
            name = "3-Cube",
            symbol = "Q₃",
            description = "3-dimensional hypercube (K₂ □ K₂ □ K₂). Full octahedral symmetry group B₃ of order 48; vertex- & edge-transitive.",
            vertices = verts,
            edges = edges
        )
    }

    fun petersen(): MathGraph {
        val outer = (0 until 5).map { i ->
            val angle = -PI / 2.0 + 2.0 * PI * i / 5.0
            GraphVertex(
                id = i,
                label = "${i + 1}",
                x = 0.50f + 0.38f * cos(angle).toFloat(),
                y = 0.50f + 0.38f * sin(angle).toFloat()
            )
        }
        val inner = (0 until 5).map { i ->
            val angle = -PI / 2.0 + 2.0 * PI * i / 5.0
            GraphVertex(
                id = i + 5,
                label = "${i + 6}",
                x = 0.50f + 0.18f * cos(angle).toFloat(),
                y = 0.50f + 0.18f * sin(angle).toFloat()
            )
        }
        val edges = mutableSetOf<GraphEdge>()
        for (i in 0 until 5) {
            edges.add(GraphEdge.of(i, (i + 1) % 5))           // outer 5-cycle
            edges.add(GraphEdge.of(i, i + 5))                 // spokes
            edges.add(GraphEdge.of(i + 5, ((i + 2) % 5) + 5)) // inner pentagram
        }
        return MathGraph(
            id = "petersen",
            name = "Petersen",
            symbol = "P(5,2)",
            description = "Kneser graph KG(5,2), girth 5, 3-regular. Remarkably, Aut(Petersen) ≅ S₅ (order 120) and it is C₄- & diamond-free.",
            vertices = outer + inner,
            edges = edges
        )
    }
}
