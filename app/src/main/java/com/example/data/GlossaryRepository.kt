package com.example.data

/**
 * Comprehensive, cross-referenced Graph Theory Glossary organized by mathematical hierarchy:
 * Vertex | Edge | Graph & Subgraph | Maps & Invariants | Automorphisms & Groups | Token Graphs | Families.
 */
object GlossaryRepository {

    val entries: List<GlossaryEntry> by lazy {
        vertexEntries + edgeEntries + graphEntries + mapsEntries + groupEntries + tokenEntries + familyEntries
    }

    private val entryById: Map<String, GlossaryEntry> by lazy {
        entries.associateBy { it.id }
    }

    fun getById(id: String): GlossaryEntry? = entryById[id]

    fun search(query: String, category: GlossaryCategory?): List<GlossaryEntry> {
        val q = query.trim().lowercase()
        return entries.filter { entry ->
            val catMatch = category == null || entry.category == category
            val textMatch = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.symbol.lowercase().contains(q) ||
                entry.shortSummary.lowercase().contains(q) ||
                entry.formalDefinition.lowercase().contains(q)
            catMatch && textMatch
        }
    }

    // region 1. VERTEX
    private val vertexEntries = listOf(
        GlossaryEntry(
            id = "neighborhood",
            title = "Neighborhood of a Vertex",
            symbol = "N(v)",
            category = GlossaryCategory.VERTEX,
            shortSummary = "The set of all vertices directly adjacent to a given vertex v.",
            formalDefinition = "For a vertex v ∈ V(G), its open neighborhood is N(v) = { u ∈ V(G) | uv ∈ E(G) }. Its closed neighborhood is N[v] = N(v) ∪ {v}.",
            intuition = "Think of N(v) as the immediate reach of v in one step. In automorphism proofs, fixing a vertex restricts where its neighbors can go because φ(N(v)) = N(φ(v)).",
            keyProperties = listOf(
                "|N(v)| = deg(v) in a simple graph.",
                "Every automorphism φ satisfies φ(N(v)) = N(φ(v)).",
                "Two non-adjacent vertices with N(x) = N(y) are open twins."
            ),
            example = "In C₄ with vertices {1, 2, 3, 4}, N(1) = {2, 4} = N(3), showing 1 and 3 are twins.",
            relatedIds = listOf("degree", "twins", "automorphism", "stabilizer"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "degree",
            title = "Degree & Minimum Degree",
            symbol = "deg(v), δ(G), Δ(G)",
            category = GlossaryCategory.VERTEX,
            shortSummary = "Number of edges incident to a vertex, plus global extrema δ(G) and Δ(G).",
            formalDefinition = "deg(v) = |N(v)| is the number of edges incident to v. The minimum degree is δ(G) = min_{v∈V} deg(v) and the maximum degree is Δ(G) = max_{v∈V} deg(v).",
            intuition = "Degree is the first local fingerprint of a vertex. Any automorphism must preserve degree, so vertices of unique degree must be fixed by all automorphisms.",
            keyProperties = listOf(
                "Handshaking Lemma: ∑_{v∈V} deg(v) = 2|E(G)|.",
                "Every automorphism preserves degree: deg(φ(v)) = deg(v).",
                "In Fₖ(G), deg(A) = |E(A, V(G) \\ A)| — the edge boundary size of A in G."
            ),
            example = "In the Star S₅ = K₁,₄, the center has degree 4 while all 4 leaves have degree 1, so the center is fixed by every φ ∈ Aut(S₅).",
            relatedIds = listOf("neighborhood", "edge_boundary", "graph_invariant", "star_graph"),
            visualizerPresetId = "s5"
        ),
        GlossaryEntry(
            id = "distance",
            title = "Distance & Diameter",
            symbol = "d(u, v), diam(G)",
            category = GlossaryCategory.VERTEX,
            shortSummary = "Length of a shortest path between two vertices, and the maximum distance across G.",
            formalDefinition = "d_G(u, v) is the minimum number of edges in a u–v path (∞ if none exists). The diameter is diam(G) = max_{u,v∈V} d_G(u, v).",
            intuition = "Distance defines a metric space on the vertices of a connected graph. Automorphisms are exact isometries of this metric.",
            keyProperties = listOf(
                "Automorphisms preserve distances: d(φ(u), φ(v)) = d(u, v).",
                "In the token graph of a path Fₖ(Pₙ), for sorted subsets A = {a₁<…<aₖ} and B = {b₁<…<bₖ}, d(A, B) = ∑ |aᵢ − bᵢ|.",
                "If G is connected, diam(G) ≤ |V(G)| − 1."
            ),
            example = "In P₄ = (1, 2, 3, 4), d(1, 4) = 3 = diam(P₄). In F₂(P₄), d({1, 2}, {3, 4}) = |1−3| + |2−4| = 4.",
            relatedIds = listOf("path", "connectivity", "ibarra_rivera", "token_graph"),
            visualizerPresetId = "p4",
            tokenLabPresetId = "p4",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "twins",
            title = "Twins & Separating Twins",
            symbol = "N(x) = N(y)",
            category = GlossaryCategory.VERTEX,
            shortSummary = "Distinct vertices sharing the exact same neighborhood; key obstruction in token graphs.",
            formalDefinition = "Distinct vertices x, y ∈ V(G) are (false/open) twins if N(x) = N(y), or true/closed twins if N[x] = N[y]. They are separating twins if G \\ {x, y} is disconnected.",
            intuition = "Twins can always be swapped by an involution (x y) ∈ Aut(G). When twins also disconnect G, tokens can be exchanged in some configurations independently of others — creating exotic non-induced automorphisms of Fₖ(G)!",
            keyProperties = listOf(
                "Swapping twins x ↔ y while fixing all other vertices is always an automorphism of G.",
                "If N(x) = N(y) and G \\ {x, y} is disconnected, Fₖ(G) can admit non-induced automorphisms.",
                "C₄ has separating twins {1, 3} and {2, 4}; K₂,ₘ has separating twins in its size-2 part."
            ),
            example = "In K₂,₃, vertices 1 and 2 satisfy N(1) = N(2) = {3, 4, 5}, and deleting {1, 2} leaves 3 isolated vertices.",
            relatedIds = listOf("neighborhood", "counterexample_c4", "fabila_monroy_theorem", "bipartite_graph"),
            visualizerPresetId = "k23",
            tokenLabPresetId = "k23",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "incidence",
            title = "Incidence & Adjacency",
            symbol = "v ∈ e, u ~ v",
            category = GlossaryCategory.VERTEX,
            shortSummary = "Fundamental binary relations between vertices and edges.",
            formalDefinition = "Two vertices u, v ∈ V(G) are adjacent (u ~ v) if {u, v} ∈ E(G). A vertex v and an edge e are incident if v ∈ e. Two edges are adjacent if they share a common endpoint.",
            intuition = "Adjacency connects vertices to vertices (captured by the adjacency matrix); incidence connects vertices to edges (captured by the incidence matrix and line graph).",
            keyProperties = listOf(
                "In a simple graph, every edge is incident to exactly 2 distinct vertices.",
                "Preserving adjacency is the defining condition of a graph homomorphism."
            ),
            example = "In a triangle K₃, every vertex is adjacent to the other two and incident to 2 edges.",
            relatedIds = listOf("neighborhood", "simple_graph_quotient", "line_graph", "homomorphism"),
            visualizerPresetId = "k4"
        )
    )
    // endregion

    // region 2. EDGE
    private val edgeEntries = listOf(
        GlossaryEntry(
            id = "simple_graph_quotient",
            title = "Simple Graph & Quotient Set",
            symbol = "G = (V, E), E ⊆ binom(V, 2)",
            category = GlossaryCategory.EDGE,
            shortSummary = "Formal construction of undirected edge sets via unordered 2-element subsets.",
            formalDefinition = "A simple undirected graph is a pair G = (V, E) where E ⊆ [V]² = binom(V, 2). Formally, [V]² is the quotient of (V × V) \\ Δ_V modulo the equivalence (x, y) ~ (y, x).",
            intuition = "Removing the diagonal Δ_V forbids self-loops; taking the quotient by (x, y) ~ (y, x) forgets direction, turning ordered pairs into unordered edges {x, y}. The same binomial notation binom(V, k) defines the vertex set of Fₖ(G).",
            keyProperties = listOf(
                "No self-loops: (x, x) ∉ E.",
                "No parallel edges: E is a set, not a multiset.",
                "Maximum number of edges on n vertices is binom(n, 2) = n(n−1)/2."
            ),
            example = "For V = {1, 2, 3, 4}, [V]² has binom(4, 2) = 6 unordered pairs; C₄ selects 4 of them.",
            relatedIds = listOf("incidence", "token_graph", "complete_graph", "order_size"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "edge_boundary",
            title = "Edge Cut / Boundary E(A, B)",
            symbol = "E(A, B)",
            category = GlossaryCategory.EDGE,
            shortSummary = "Set of edges with one endpoint in subset A and the other in subset B.",
            formalDefinition = "For subsets A, B ⊆ V(G), E(A, B) = { {u, v} ∈ E(G) | u ∈ A, v ∈ B }. The edge boundary of A is ∂A = E(A, V(G) \\ A).",
            intuition = "E(A, V \\ A) counts exactly how many single-token moves can leave configuration A in the token graph Fₖ(G)!",
            keyProperties = listOf(
                "For any configuration A ∈ V(Fₖ(G)), deg_{Fₖ(G)}(A) = |E(A, V(G) \\ A)|.",
                "G is connected iff E(A, V \\ A) ≠ ∅ for every non-empty proper subset A ⊂ V(G)."
            ),
            example = "In C₄, for A = {1, 3} (opposite corners), every edge of C₄ has one end in A and one in {2, 4}, so deg_{F₂(C₄)}({1, 3}) = 4.",
            relatedIds = listOf("degree", "token_graph", "connectivity", "counterexample_c4"),
            tokenLabPresetId = "c4",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "matching",
            title = "Matching & Independent Edges",
            symbol = "M ⊆ E(G)",
            category = GlossaryCategory.EDGE,
            shortSummary = "A set of pairwise non-adjacent edges sharing no common vertices.",
            formalDefinition = "A matching M ⊆ E(G) is a subset of edges such that no two edges in M share an endpoint. M is a perfect matching if every vertex of G is incident to an edge in M.",
            intuition = "In a token graph Fₖ(G), two disjoint edges (a 2-matching!) allow two tokens to slide independently in either order — always generating an induced 4-cycle in Fₖ(G).",
            keyProperties = listOf(
                "A perfect matching is a 1-regular spanning subgraph.",
                "Every pair of disjoint edges {a, b}, {c, d} generates 4-cycles in Fₖ(G) for k ≥ 2.",
                "Independent vertices and independent edges (matchings) are dual notions via the line graph L(G)."
            ),
            example = "In C₄, {{1, 2}, {3, 4}} and {{2, 3}, {4, 1}} are the two perfect matchings.",
            relatedIds = listOf("spanning_subgraph", "independent_set", "induced_4cycles_token", "line_graph"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "cut_edge",
            title = "Bridge (Cut Edge) & Cut Vertex",
            symbol = "G − e, G − v",
            category = GlossaryCategory.EDGE,
            shortSummary = "An edge or vertex whose deletion increases the number of connected components.",
            formalDefinition = "An edge e ∈ E(G) is a bridge if c(G − e) > c(G). A vertex v ∈ V(G) is a cut vertex (articulation point) if c(G − v) > c(G).",
            intuition = "Bridges are edges that lie on no cycle. Trees are connected graphs in which every single edge is a bridge.",
            keyProperties = listOf(
                "An edge is a bridge iff it belongs to no cycle of G.",
                "Automorphisms map bridges to bridges and cut vertices to cut vertices."
            ),
            example = "In P₄, all 3 edges are bridges and vertices 2, 3 are cut vertices.",
            relatedIds = listOf("connectivity", "tree", "menger_theorem", "path"),
            visualizerPresetId = "p4"
        )
    )
    // endregion

    // region 3. GRAPH & SUBGRAPH
    private val graphEntries = listOf(
        GlossaryEntry(
            id = "order_size",
            title = "Order & Size of a Graph",
            symbol = "|V(G)|, |E(G)|",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Order is the number of vertices n; size is the number of edges m.",
            formalDefinition = "The order of G = (V, E) is n = |V(G)| and its size is m = |E(G)|.",
            intuition = "Order and size are the two simplest graph invariants: isomorphic graphs must always have the same order and the same size.",
            keyProperties = listOf(
                "0 ≤ |E(G)| ≤ binom(|V(G)|, 2).",
                "For a token graph Fₖ(G), its order is binom(|V(G)|, k).",
                "A tree of order n always has size n − 1."
            ),
            example = "The Petersen graph has order 10 and size 15; Q₃ has order 8 and size 12.",
            relatedIds = listOf("graph_invariant", "simple_graph_quotient", "degree", "token_graph"),
            visualizerPresetId = "petersen"
        ),
        GlossaryEntry(
            id = "subgraph",
            title = "Subgraph",
            symbol = "H ⊆ G",
            category = GlossaryCategory.GRAPH,
            shortSummary = "A graph formed from a subset of vertices and a compatible subset of edges.",
            formalDefinition = "H = (W, F) is a subgraph of G = (V, E) if W ⊆ V, F ⊆ E, and F ⊆ [W]² (every edge in F has both endpoints inside W).",
            intuition = "As noted in nLab / Diestel, requiring F ⊆ [W]² guarantees H is itself a valid graph — you cannot keep an edge without keeping both its endpoints.",
            keyProperties = listOf(
                "A subgraph may drop edges even between kept vertices.",
                "Every induced subgraph and every spanning subgraph is a subgraph."
            ),
            example = "P₄ is a subgraph of C₄ (obtained by deleting one edge), and also of K₄.",
            relatedIds = listOf("induced_subgraph", "spanning_subgraph", "union_intersection", "graph_minor"),
            visualizerPresetId = "house"
        ),
        GlossaryEntry(
            id = "induced_subgraph",
            title = "Induced Subgraph",
            symbol = "G[W]",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Subgraph keeping ALL edges of G whose endpoints lie inside W.",
            formalDefinition = "For W ⊆ V(G), the subgraph induced by W is G[W] = (W, E ∩ [W]²). That is, u, v ∈ W are adjacent in G[W] iff they are adjacent in G.",
            intuition = "You choose only vertices — the ambient graph forces all edges between them. Crucially, the Fabila-Monroy & Trujillo-Negrete theorem forbids INDUCED C₄ and INDUCED diamonds (having a non-induced C₄ inside K₄ is different!).",
            keyProperties = listOf(
                "In model theory, an induced subgraph is a substructure of a relational structure.",
                "A spanning subgraph is induced iff it equals G itself.",
                "Automorphisms map induced subgraphs to isomorphic induced subgraphs."
            ),
            example = "In the House graph, the 4 base vertices induce C₄, whereas in K₄ any 4 vertices induce K₄ (NOT an induced C₄).",
            relatedIds = listOf("subgraph", "spanning_subgraph", "fabila_monroy_theorem", "diamond_graph"),
            visualizerPresetId = "house"
        ),
        GlossaryEntry(
            id = "spanning_subgraph",
            title = "Spanning Subgraph",
            symbol = "W = V(G)",
            category = GlossaryCategory.GRAPH,
            shortSummary = "A subgraph containing every vertex of G (with a subset of edges).",
            formalDefinition = "A subgraph H = (W, F) of G = (V, E) is spanning if W = V(G).",
            intuition = "Somewhat counterintuitively, a spanning subgraph is almost never induced (only when H = G). The three classic spanning subgraphs are spanning trees, Hamiltonian cycles, and perfect matchings.",
            keyProperties = listOf(
                "Every connected graph has at least one spanning tree.",
                "A Hamiltonian cycle is a spanning cycle Cₙ ⊆ G.",
                "A perfect matching is a 1-regular spanning subgraph."
            ),
            example = "C₄ is a spanning cycle of the Diamond K₄−e and of K₄.",
            relatedIds = listOf("subgraph", "induced_subgraph", "tree", "matching"),
            visualizerPresetId = "diamond"
        ),
        GlossaryEntry(
            id = "union_intersection",
            title = "Union & Intersection of Graphs",
            symbol = "G ∪ G′, G ∩ G′",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Set-theoretic combination of two graphs' vertex and edge sets.",
            formalDefinition = "Given G = (V, E) and G′ = (V′, E′): their union is G ∪ G′ = (V ∪ V′, E ∪ E′) and their intersection is G ∩ G′ = (V ∩ V′, E ∩ E′).",
            intuition = "Graph union overlays two graphs on shared vertices; graph intersection keeps only the vertices and edges present in both.",
            keyProperties = listOf(
                "If V ∩ V′ = ∅, G ∪ G′ is the disjoint union G + G′.",
                "If G and G′ are subgraphs of H, so are G ∪ G′ and G ∩ G′."
            ),
            example = "The Diamond K₄−e is the union of two triangles sharing a single edge.",
            relatedIds = listOf("subgraph", "cartesian_product", "complement_graph"),
            visualizerPresetId = "diamond"
        ),
        GlossaryEntry(
            id = "complement_graph",
            title = "Graph Complement",
            symbol = "Ḡ",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Graph on the same vertices where edges and non-edges are swapped.",
            formalDefinition = "The complement of G = (V, E) is Ḡ = (V, [V]² \\ E): distinct u, v are adjacent in Ḡ iff they are NOT adjacent in G.",
            intuition = "Because bijections preserving edges also preserve non-edges, a graph and its complement ALWAYS have the exact same automorphism group!",
            keyProperties = listOf(
                "Aut(G) = Aut(Ḡ) as permutation groups on V(G)!",
                "G is self-complementary if G ≅ Ḡ (e.g., P₄ and C₅).",
                "Cliques in G correspond to independent sets in Ḡ."
            ),
            example = "P₄ and C₅ are self-complementary: P₄ ≅ P̄₄ and C₅ ≅ C̄₅.",
            relatedIds = listOf("automorphism", "automorphism_group", "independent_set", "path"),
            visualizerPresetId = "c5"
        ),
        GlossaryEntry(
            id = "path",
            title = "Path & Cycle",
            symbol = "Pₙ, Cₙ",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Linear chain of distinct vertices (path) and closed loop (cycle).",
            formalDefinition = "A path Pₙ has vertices {1,…,n} and edges {i, i+1}. A cycle Cₙ (n ≥ 3) adds the closing edge {n, 1}.",
            intuition = "Paths and cycles are the building blocks of connectivity, distance, girth, and the earliest solved families in token graph automorphism theory.",
            keyProperties = listOf(
                "Aut(Pₙ) ≅ ℤ₂ for n ≥ 2 (single end-to-end reversal).",
                "Aut(Cₙ) ≅ Dₙ (order 2n) for n ≥ 3.",
                "Girth of G is the length of its shortest cycle (∞ if acyclic)."
            ),
            example = "C₅ has girth 5 and Aut(C₅) ≅ D₅ of order 10.",
            relatedIds = listOf("distance", "tree", "dihedral_group", "ibarra_rivera"),
            visualizerPresetId = "c5"
        ),
        GlossaryEntry(
            id = "tree",
            title = "Tree",
            symbol = "T",
            category = GlossaryCategory.GRAPH,
            shortSummary = "A connected graph with no cycles.",
            formalDefinition = "A tree is a connected acyclic graph. Equivalently, there is a unique simple path between every pair of vertices.",
            intuition = "Trees are minimally connected and maximally acyclic. Because they have no C₄ or diamond, every tree obeys the Fabila-Monroy & Trujillo-Negrete theorem!",
            keyProperties = listOf(
                "A tree of order n has exactly n − 1 edges.",
                "Every tree is bipartite and contains no induced C₄ or diamond.",
                "Smallest asymmetric (rigid) tree has 7 vertices (T₇)."
            ),
            example = "The Asymmetric Tree T₇ has branches of lengths 1, 2, 3 from one root, forcing Aut(T₇) = {id}.",
            relatedIds = listOf("spanning_subgraph", "asymmetric_graph", "bipartite_graph", "fabila_monroy_theorem"),
            visualizerPresetId = "rigid_tree"
        ),
        GlossaryEntry(
            id = "bipartite_graph",
            title = "Bipartite & Complete Bipartite",
            symbol = "K_{m,n}",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Vertices split into two independent sets with edges only between them.",
            formalDefinition = "G is bipartite if V(G) = X ⊔ Y with every edge having one end in X and one in Y. In K_{m,n}, every x ∈ X is adjacent to every y ∈ Y.",
            intuition = "Bipartite graphs have no odd cycles. Remarkably, F₂(C₄) is isomorphic to K₂,₄ — which has 2 · 4! = 48 automorphisms!",
            keyProperties = listOf(
                "G is bipartite iff it contains no odd cycles.",
                "Aut(K_{m,n}) ≅ Sₘ × Sₙ if m ≠ n, and (Sₙ × Sₙ) ⋊ ℤ₂ if m = n.",
                "All hypercubes Q_d, trees, and even cycles C_{2k} are bipartite."
            ),
            example = "K₂,₄ has |Aut(K₂,₄)| = 2! · 4! = 48.",
            relatedIds = listOf("independent_set", "twins", "counterexample_c4", "star_graph"),
            visualizerPresetId = "k24"
        ),
        GlossaryEntry(
            id = "independent_set",
            title = "Independent Set & Clique",
            symbol = "α(G), ω(G)",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Pairwise non-adjacent vertices (independent set) vs pairwise adjacent vertices (clique).",
            formalDefinition = "S ⊆ V(G) is an independent set if E(G[S]) = ∅ (max size α(G)). K ⊆ V(G) is a clique if G[K] is complete (max size ω(G)).",
            intuition = "In Diestel's definition of graph homomorphism φ : G → H, the preimage φ⁻¹(x′) of every vertex in H is ALWAYS an independent set in G!",
            keyProperties = listOf(
                "ω(G) = α(Ḡ) is a fundamental graph invariant.",
                "For any homomorphism φ : G → H and x′ ∈ V(H), φ⁻¹(x′) is an independent set.",
                "A proper k-coloring partitions V(G) into k independent sets."
            ),
            example = "In K₂,₃, the two parts {1, 2} and {3, 4, 5} are maximal independent sets (α = 3, ω = 2).",
            relatedIds = listOf("homomorphism", "bipartite_graph", "complement_graph", "graph_invariant"),
            visualizerPresetId = "k23"
        ),
        GlossaryEntry(
            id = "connectivity",
            title = "Connectivity & Menger's Theorem",
            symbol = "κ(G)",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Minimum vertices needed to disconnect G; dual to internally disjoint paths.",
            formalDefinition = "The vertex connectivity κ(G) is the minimum size of a vertex cut S ⊂ V(G) whose removal disconnects G (or reduces it to K₁).",
            intuition = "Menger's Theorem bridges cuts and paths: the minimum separating set size equals the maximum number of internally disjoint paths.",
            keyProperties = listOf(
                "κ(G) ≤ λ(G) ≤ δ(G) (vertex connectivity ≤ edge connectivity ≤ min degree).",
                "Menger's Theorem: for non-adjacent u, v, min u–v separator = max internally disjoint u–v paths.",
                "Token graph connectivity κ(Fₖ(G)) is a major active research topic."
            ),
            example = "The 3-Cube Q₃ is 3-connected: κ(Q₃) = δ(Q₃) = 3.",
            relatedIds = listOf("cut_edge", "menger_theorem", "distance", "hypercube"),
            visualizerPresetId = "q3"
        ),
        GlossaryEntry(
            id = "menger_theorem",
            title = "Menger's Theorem",
            symbol = "min cut = max paths",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Characterizes k-connectivity via k internally disjoint paths between every pair.",
            formalDefinition = "Let A, B ⊆ V(G). The minimum number of vertices separating A from B equals the maximum number of disjoint A–B paths. Consequently, G is k-connected iff every pair of vertices is joined by k internally disjoint paths.",
            intuition = "One of the cornerstones of structural graph theory (1927), providing both a duality theorem and a polynomial-time certificate of connectivity.",
            keyProperties = listOf(
                "Implies max-flow min-cut on unit-capacity networks.",
                "Used to study vertex-connectivity of token graphs Fₖ(G)."
            ),
            example = "In C₄, any two opposite corners {1, 3} have 2 internally disjoint paths (1–2–3 and 1–4–3), matching κ(C₄) = 2.",
            relatedIds = listOf("connectivity", "cut_edge", "path"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "cartesian_product",
            title = "Cartesian Product of Graphs",
            symbol = "G □ H",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Grid-like product where edges change exactly one coordinate at a time.",
            formalDefinition = "V(G □ H) = V(G) × V(H), and (u₁, v₁) ~ (u₂, v₂) iff either (u₁ = u₂ and v₁v₂ ∈ E(H)) or (v₁ = v₂ and u₁u₂ ∈ E(G)).",
            intuition = "Just like a token graph moves ONE token at a time, the Cartesian product moves ONE coordinate at a time! Hypercubes are iterated Cartesian products of K₂.",
            keyProperties = listOf(
                "Q_d = K₂ □ K₂ □ … □ K₂ (d times).",
                "C₄ = K₂ □ K₂.",
                "Every pair of disjoint edges in G creates a K₂ □ K₂ = C₄ inside Fₖ(G)."
            ),
            example = "Q₃ = C₄ □ K₂ has 8 vertices and 12 edges.",
            relatedIds = listOf("hypercube", "induced_4cycles_token", "union_intersection"),
            visualizerPresetId = "q3"
        ),
        GlossaryEntry(
            id = "line_graph",
            title = "Line Graph",
            symbol = "L(G)",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Graph whose vertices are the edges of G, adjacent when they share an endpoint.",
            formalDefinition = "V(L(G)) = E(G), and two edges e, f ∈ E(G) are adjacent in L(G) iff |e ∩ f| = 1.",
            intuition = "Whitney's Isomorphism Theorem shows almost every connected graph can be reconstructed uniquely (and in polynomial time!) from its line graph L(G) — inspiring the reconstruction problem for token graphs Fₖ(G)!",
            keyProperties = listOf(
                "Whitney's Theorem: connected graphs G, H with L(G) ≅ L(H) satisfy G ≅ H, except the pair {K₃, K₁,₃}.",
                "Reconstruction of G from L(G) runs in linear/polynomial time (Roussopoulos / Lehot).",
                "Notice: F₂(G) has vertices binom(V, 2), whereas L(G) restricts to E(G) ⊆ binom(V, 2)."
            ),
            example = "L(C₄) ≅ C₄, while L(K₁,₃) ≅ K₃ ≅ L(K₃).",
            relatedIds = listOf("incidence", "matching", "token_graph", "fabila_monroy_theorem"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "graph_minor",
            title = "Graph Minor",
            symbol = "H ⪯ G",
            category = GlossaryCategory.GRAPH,
            shortSummary = "A graph obtained from G by deleting vertices/edges and contracting edges.",
            formalDefinition = "H is a minor of G if H is isomorphic to a graph obtained from a subgraph of G by a finite sequence of edge contractions (identifying adjacent endpoints into a single vertex).",
            intuition = "Famously discussed in Lawvere's Como lecture on categorical clarity: unlike subgraphs or induced subgraphs, minors also allow collapsing edges. Robertson–Seymour proved finite graphs are well-quasi-ordered under the minor relation.",
            keyProperties = listOf(
                "Wagner's Theorem: G is planar iff it contains neither K₅ nor K₃,₃ as a minor.",
                "Every subgraph is a minor, but not conversely (Petersen has K₅ as a minor, not a subgraph)."
            ),
            example = "Contracting the 5 spoke edges of the Petersen graph yields K₅ as a minor!",
            relatedIds = listOf("subgraph", "induced_subgraph", "petersen_graph"),
            visualizerPresetId = "petersen"
        ),
        GlossaryEntry(
            id = "adjacency_matrix",
            title = "Adjacency Matrix",
            symbol = "A(G) ∈ {0,1}^{n×n}",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Symmetric n × n binary matrix encoding which pairs of vertices share an edge.",
            formalDefinition = "For a labeled graph G with vertices {v₁, …, vₙ}, its adjacency matrix A(G) has entry A_{ij} = 1 if vᵢvⱼ ∈ E(G) and A_{ij} = 0 otherwise.",
            intuition = "Translates combinatorics into linear algebra! A permutation matrix P represents an automorphism of G if and only if P commutes with A(G): P A(G) Pᵀ = A(G).",
            keyProperties = listOf(
                "For simple undirected graphs, A(G) is real symmetric with zeros on the diagonal.",
                "Automorphism criterion: φ ∈ Aut(G) ⟺ P_φ A(G) = A(G) P_φ.",
                "The (i, j) entry of A(G)ᵏ counts the number of walks of length k from vᵢ to vⱼ.",
                "Row sums of A(G) equal vertex degrees deg(vᵢ)."
            ),
            example = "For C₄ = (1, 2, 3, 4), A(C₄) has 1s on super/sub-diagonals and corners (1,4), (4,1), with eigenvalues {2, 0, 0, −2}.",
            relatedIds = listOf("incidence_matrix", "laplacian_matrix", "automorphism", "incidence"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "incidence_matrix",
            title = "Incidence Matrix",
            symbol = "B(G) ∈ {0,1}^{n×m}",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Vertex-by-edge matrix recording which vertices are endpoints of each edge.",
            formalDefinition = "The incidence matrix B(G) of G = (V, E) is the |V| × |E| matrix with B_{v,e} = 1 if vertex v is incident to edge e, and 0 otherwise.",
            intuition = "Captures vertex-edge incidence directly and connects a graph G to its line graph L(G) via BᵀB = A(L(G)) + 2I.",
            keyProperties = listOf(
                "Every column of B(G) sums to 2 (each edge has 2 endpoints).",
                "Every row v sums to deg(v).",
                "B(G)B(G)ᵀ = D(G) + A(G) (signless Laplacian)."
            ),
            example = "For C₄, B(C₄) is a 4 × 4 matrix with exactly two 1s in every row and every column.",
            relatedIds = listOf("adjacency_matrix", "laplacian_matrix", "incidence", "line_graph"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "laplacian_matrix",
            title = "Laplacian Matrix",
            symbol = "L(G) = D(G) − A(G)",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Degree matrix minus adjacency matrix; encodes connectivity and spanning trees.",
            formalDefinition = "L(G) = D(G) − A(G), where D(G) = diag(deg(v₁), …, deg(vₙ)). Equivalently, L_{ii} = deg(vᵢ) and L_{ij} = −1 if vᵢ ~ vⱼ.",
            intuition = "The discrete analogue of the Laplacian operator in physics and geometry. Its eigenvalues reveal connected components, algebraic connectivity (Fiedler value), and the exact number of spanning trees.",
            keyProperties = listOf(
                "L(G) is symmetric positive semi-definite with smallest eigenvalue λ₁ = 0.",
                "Multiplicity of eigenvalue 0 equals the number of connected components of G.",
                "Kirchhoff's Matrix-Tree Theorem: any cofactor of L(G) equals the number of spanning trees of G."
            ),
            example = "For K₄, L(K₄) = 4I − J has eigenvalues {0, 4, 4, 4}, yielding 4² = 16 spanning trees.",
            relatedIds = listOf("adjacency_matrix", "incidence_matrix", "connectivity", "spanning_subgraph"),
            visualizerPresetId = "k4"
        ),
        GlossaryEntry(
            id = "chromatic_number",
            title = "Chromatic Number",
            symbol = "χ(G)",
            category = GlossaryCategory.GRAPH,
            shortSummary = "Minimum number of colors needed to color V(G) so no adjacent vertices share a color.",
            formalDefinition = "χ(G) is the smallest integer k ≥ 1 such that there exists a graph homomorphism φ : G → Kₖ (a proper k-coloring).",
            intuition = "Partitions V(G) into the fewest possible independent sets. Bipartite graphs are precisely the graphs with χ(G) ≤ 2.",
            keyProperties = listOf(
                "ω(G) ≤ χ(G) ≤ Δ(G) + 1 (and Brooks' Theorem improves the upper bound to Δ(G) except for Kₙ and odd cycles).",
                "χ(G) = 2 iff G is bipartite with at least one edge.",
                "χ(G) is a classic graph invariant."
            ),
            example = "C₄ and Q₃ have χ = 2; C₅ and the Petersen graph have χ = 3; K₄ has χ = 4.",
            relatedIds = listOf("homomorphism", "independent_set", "bipartite_graph", "graph_invariant"),
            visualizerPresetId = "petersen"
        ),
        GlossaryEntry(
            id = "planar_graph",
            title = "Planar Graph",
            symbol = "K₅, K₃,₃ ⋠ G",
            category = GlossaryCategory.GRAPH,
            shortSummary = "A graph that can be drawn in the plane with no crossing edges.",
            formalDefinition = "G is planar if it admits an embedding into ℝ² where vertices map to distinct points and edges map to simple curves intersecting only at shared endpoints.",
            intuition = "By Kuratowski's and Wagner's theorems, non-planarity is completely characterized by containing K₅ or K₃,₃ as a subdivision or minor.",
            keyProperties = listOf(
                "Euler's Formula (connected planar G): |V| − |E| + |F| = 2.",
                "Every simple planar graph with n ≥ 3 has |E| ≤ 3n − 6.",
                "Four Color Theorem: every planar graph satisfies χ(G) ≤ 4."
            ),
            example = "Q₃, W₅, and K₄ are planar; K₃,₃ and the Petersen graph are non-planar.",
            relatedIds = listOf("graph_minor", "chromatic_number", "hypercube", "petersen_graph"),
            visualizerPresetId = "q3"
        )
    )
    // endregion

    // region 4. MAPS & INVARIANTS
    private val mapsEntries = listOf(
        GlossaryEntry(
            id = "homomorphism",
            title = "Graph Homomorphism",
            symbol = "φ : G → H",
            category = GlossaryCategory.MAPS,
            shortSummary = "An adjacency-preserving map between vertex sets.",
            formalDefinition = "A map φ : V(G) → V(H) is a homomorphism if uv ∈ E(G) ⟹ φ(u)φ(v) ∈ E(H).",
            intuition = "Defined solely on vertex sets! Because simple graphs have no loops, adjacent vertices in G can never map to the same vertex in H — which immediately forces every fiber φ⁻¹(x′) to be an independent set.",
            keyProperties = listOf(
                "For every x′ ∈ φ(V(G)), the preimage φ⁻¹(x′) is an independent set in G.",
                "A proper k-coloring of G is literally a homomorphism G → Kₖ.",
                "Does NOT need to be injective or preserve non-edges."
            ),
            example = "Any bipartite graph G admits a homomorphism G → K₂ (its 2-coloring).",
            relatedIds = listOf("isomorphism", "automorphism", "independent_set", "bipartite_graph"),
            visualizerPresetId = "k23"
        ),
        GlossaryEntry(
            id = "isomorphism",
            title = "Graph Isomorphism",
            symbol = "G ≅ H",
            category = GlossaryCategory.MAPS,
            shortSummary = "A structure-preserving bijection between two graphs.",
            formalDefinition = "A bijection φ : V(G) → V(H) such that uv ∈ E(G) ⟺ φ(u)φ(v) ∈ E(H) for all u, v ∈ V(G).",
            intuition = "Two isomorphic graphs are the exact same abstract network up to relabeling vertices. For example, F₂(C₄) ≅ K₂,₄ and Fₖ(G) ≅ F_{n−k}(G).",
            keyProperties = listOf(
                "Isomorphism is an equivalence relation on the class of all graphs.",
                "Preserves every graph invariant (order, size, degree sequence, spectrum, Aut group).",
                "An automorphism is simply an isomorphism from G onto itself."
            ),
            example = "F₂(C₄) ≅ K₂,₄ via mapping diagonals {1,3}, {2,4} to the size-2 part and edges {1,2}, {2,3}, {3,4}, {1,4} to the size-4 part.",
            relatedIds = listOf("homomorphism", "automorphism", "graph_invariant", "complement_isomorphism"),
            visualizerPresetId = "k24",
            tokenLabPresetId = "c4",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "automorphism",
            title = "Automorphism",
            symbol = "φ ∈ Aut(G)",
            category = GlossaryCategory.MAPS,
            shortSummary = "A symmetry of G: a vertex bijection preserving both adjacency and non-adjacency.",
            formalDefinition = "An automorphism of G is an isomorphism φ : G → G, i.e., a bijection φ : V(G) → V(G) such that uv ∈ E(G) ⟺ φ(u)φ(v) ∈ E(G). Equivalently, P_φ A(G) = A(G) P_φ.",
            intuition = "An automorphism rearranges the vertex labels without changing a single connection in the graph. Watch vertices glide along curved arrows in the Visualizer while the edge structure remains unchanged!",
            keyProperties = listOf(
                "Preserves adjacency, non-adjacency, degrees, neighborhoods, and shortest-path distances.",
                "Every graph has at least the identity automorphism id(v) = v.",
                "The set of all automorphisms forms a group under composition: (Aut(G), ∘)."
            ),
            example = "On C₄ = (1, 2, 3, 4), the 90° rotation φ = (1 2 3 4) and the diagonal flip ψ = (1 3) are both automorphisms.",
            relatedIds = listOf("automorphism_group", "adjacency_matrix", "isomorphism", "cycle_notation", "induced_automorphism"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "graph_property",
            title = "Graph Property",
            symbol = "𝒫 (closed under ≅)",
            category = GlossaryCategory.MAPS,
            shortSummary = "A class of graphs closed under isomorphism.",
            formalDefinition = "A class 𝒫 of graphs is a graph property if whenever G ∈ 𝒫 and G ≅ H, we also have H ∈ 𝒫.",
            intuition = "Properties depend only on structure, never on vertex labels: 'being bipartite', 'containing a triangle', or 'being C₄-free' are graph properties.",
            keyProperties = listOf(
                "Equivalent to a Boolean-valued graph invariant f : {Graphs} → {0, 1}.",
                "Hereditary properties are closed under taking induced subgraphs (e.g., being C₄- and diamond-free)."
            ),
            example = "'Being connected' and 'containing no induced C₄ or diamond' are graph properties.",
            relatedIds = listOf("graph_invariant", "isomorphism", "induced_subgraph"),
            visualizerPresetId = "c5"
        ),
        GlossaryEntry(
            id = "graph_invariant",
            title = "Graph Invariant",
            symbol = "f(G) = f(G′)",
            category = GlossaryCategory.MAPS,
            shortSummary = "A function on graphs that takes the same value on isomorphic graphs.",
            formalDefinition = "A function f : {Graphs} → X is a graph invariant if G ≅ G′ ⟹ f(G) = f(G′). Equivalently, f factors through isomorphism equivalence classes.",
            intuition = "Invariants let you prove two graphs are NOT isomorphic: if any invariant differs (degree sequence, |Aut(G)|, girth, clique number), they cannot be isomorphic.",
            keyProperties = listOf(
                "Classic invariants: order |V|, size |E|, degree sequence, clique number ω(G), chromatic number χ(G), and |Aut(G)|.",
                "Different values prove G ≇ H; equal values do NOT always prove G ≅ H."
            ),
            example = "F₂(C₄) has degree sequence (4,4,2,2,2,2) and |Aut| = 48 — matching K₂,₄ and distinguishing it from any graph with |Aut| = 16.",
            relatedIds = listOf("graph_property", "isomorphism", "order_size", "degree"),
            visualizerPresetId = "k24"
        )
    )
    // endregion

    // region 5. AUTOMORPHISMS & GROUPS
    private val groupEntries = listOf(
        GlossaryEntry(
            id = "automorphism_group",
            title = "Automorphism Group",
            symbol = "(Aut(G), ∘)",
            category = GlossaryCategory.GROUPS,
            shortSummary = "The group of all symmetries of G under function composition.",
            formalDefinition = "Aut(G) is the subgroup of the symmetric group Sym(V(G)) consisting of all automorphisms of G, equipped with composition (φ ∘ ψ)(v) = φ(ψ(v)).",
            intuition = "Aut(G) measures the algebraic symmetry of G. By Frucht's Theorem (1939), EVERY finite group is isomorphic to Aut(G) for some finite graph G!",
            keyProperties = listOf(
                "Closed under composition and inverses; contains id.",
                "Order satisfies 1 ≤ |Aut(G)| ≤ n! (reaching n! only for Kₙ and K̄ₙ).",
                "Aut(G) = Aut(Ḡ) always."
            ),
            example = "Aut(C₄) ≅ D₄ (order 8), Aut(K₄) ≅ S₄ (order 24), Aut(Petersen) ≅ S₅ (order 120).",
            relatedIds = listOf("automorphism", "orbit_stabilizer", "cayley_table", "dihedral_group"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "cycle_notation",
            title = "Disjoint Cycle Notation",
            symbol = "(a₁ a₂ … aᵣ)",
            category = GlossaryCategory.GROUPS,
            shortSummary = "Compact algebraic representation of a permutation as disjoint cycles.",
            formalDefinition = "Every finite permutation decomposes uniquely (up to cycle order) into disjoint cycles (a₁ a₂ … aᵣ) meaning a₁ ↦ a₂ ↦ … ↦ aᵣ ↦ a₁. Fixed points (1-cycles) are omitted; the identity is written id.",
            intuition = "Cycle notation lets you read an automorphism's geometry at a glance: 2-cycles are reflections/swaps, k-cycles are k-fold rotations, and omitted vertices are fixed points.",
            keyProperties = listOf(
                "Disjoint cycles commute: (1 2)(3 4) = (3 4)(1 2).",
                "The order of φ is the lcm of its disjoint cycle lengths.",
                "The inverse reverses every cycle: (1 2 3 4)⁻¹ = (1 4 3 2)."
            ),
            example = "In C₄, (1 2 3 4) has order 4 (no fixed points), while (2 4) has order 2 and fixes {1, 3}.",
            relatedIds = listOf("automorphism", "permutation_order", "orbit", "stabilizer"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "permutation_order",
            title = "Order of an Automorphism",
            symbol = "ord(φ)",
            category = GlossaryCategory.GROUPS,
            shortSummary = "Smallest positive integer m such that applying φ m times returns to id.",
            formalDefinition = "ord(φ) = min { m ≥ 1 | φᵐ = id }. When φ is written as disjoint cycles of lengths L₁, …, Lₜ, ord(φ) = lcm(L₁, …, Lₜ).",
            intuition = "Order counts how many times you must animate a symmetry before every vertex lands back on its starting spot.",
            keyProperties = listOf(
                "By Lagrange's Theorem, ord(φ) always divides |Aut(G)|.",
                "Elements of order 2 are involutions (φ = φ⁻¹), such as reflections and the complement automorphism c."
            ),
            example = "In D₄ = Aut(C₄), there is 1 element of order 1, 5 elements of order 2, and 2 elements of order 4.",
            relatedIds = listOf("cycle_notation", "automorphism_group", "cayley_table"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "orbit",
            title = "Vertex Orbit",
            symbol = "Orb(v)",
            category = GlossaryCategory.GROUPS,
            shortSummary = "All vertices that v can be mapped to by some automorphism of G.",
            formalDefinition = "Orb(v) = { φ(v) | φ ∈ Aut(G) } ⊆ V(G).",
            intuition = "Vertices in the same orbit are structurally indistinguishable! Orbits partition V(G) into disjoint equivalence classes — switch to Orbit Mode in the Visualizer to see them color-coded.",
            keyProperties = listOf(
                "Orbits partition V(G) into disjoint subsets.",
                "All vertices in the same orbit have the exact same degree and local structure.",
                "G is vertex-transitive iff it has only 1 orbit."
            ),
            example = "In Diamond K₄−e, there are 2 orbits: the degree-3 bridge vertices {2, 4} and the degree-2 tips {1, 3}.",
            relatedIds = listOf("stabilizer", "orbit_stabilizer", "vertex_transitive", "automorphism_group"),
            visualizerPresetId = "diamond"
        ),
        GlossaryEntry(
            id = "stabilizer",
            title = "Vertex Stabilizer",
            symbol = "Stab(v)",
            category = GlossaryCategory.GROUPS,
            shortSummary = "The subgroup of automorphisms that hold vertex v fixed.",
            formalDefinition = "Stab(v) = { φ ∈ Aut(G) | φ(v) = v } ≤ Aut(G).",
            intuition = "Pinned-vertex symmetries! Ibarra–Rivera's proofs choose a vertex v distinguished by its degree to bound |Orb(v)|, then show any φ ∈ Stab(v) is forced by its action on N(v).",
            keyProperties = listOf(
                "Stab(v) is always a subgroup of Aut(G).",
                "Every φ ∈ Stab(v) restricts to a permutation of N(v).",
                "Tap any vertex in Stabilizer Mode in the Visualizer to inspect Stab(v) live."
            ),
            example = "In C₄, fixing vertex 1 leaves only {id, (2 4)}, so |Stab(1)| = 2 while |Orb(1)| = 4, giving 4 × 2 = 8 = |D₄|.",
            relatedIds = listOf("orbit", "orbit_stabilizer", "neighborhood", "ibarra_rivera"),
            visualizerPresetId = "c4"
        ),
        GlossaryEntry(
            id = "orbit_stabilizer",
            title = "Orbit–Stabilizer Theorem",
            symbol = "|Aut(G)| = |Orb(v)| · |Stab(v)|",
            category = GlossaryCategory.GROUPS,
            shortSummary = "Fundamental counting identity linking group order, orbit size, and stabilizer size.",
            formalDefinition = "For any vertex v ∈ V(G), the group order satisfies |Aut(G)| = |Orb(v)| · |Stab(v)|.",
            intuition = "The single most powerful tool for computing |Aut(G)| by hand — explicitly highlighted in your notes on Ibarra–Rivera's proofs!",
            keyProperties = listOf(
                "Pick a vertex v with small orbit (e.g., unique or rare degree) to simplify counting.",
                "Both |Orb(v)| and |Stab(v)| divide |Aut(G)|.",
                "Verified live for every vertex in the Visualizer's Stabilizer Mode!"
            ),
            example = "In Wheel W₅, the hub has |Orb(1)| = 1 (unique degree 4), and Stab(1) ≅ Aut(C₄) = D₄ (order 8), so |Aut(W₅)| = 1 × 8 = 8.",
            relatedIds = listOf("orbit", "stabilizer", "automorphism_group", "ibarra_rivera"),
            visualizerPresetId = "w5"
        ),
        GlossaryEntry(
            id = "vertex_transitive",
            title = "Vertex- & Edge-Transitive",
            symbol = "|Orbits| = 1",
            category = GlossaryCategory.GROUPS,
            shortSummary = "Graphs where every vertex (or every edge) looks completely identical.",
            formalDefinition = "G is vertex-transitive if for every u, v ∈ V(G) there exists φ ∈ Aut(G) with φ(u) = v. G is edge-transitive if Aut(G) acts transitively on E(G).",
            intuition = "Vertex-transitive graphs have maximal global uniformity — every vertex sits in one single orbit, so they must be regular.",
            keyProperties = listOf(
                "Every vertex-transitive graph is regular (all degrees equal).",
                "Cycles Cₙ, Kₙ, Q_d, and the Petersen graph are both vertex- and edge-transitive.",
                "K₂,₃ is edge-transitive but NOT vertex-transitive (2 orbits of degrees 3 and 2)."
            ),
            example = "Q₃ and Petersen are both vertex- and edge-transitive; K₂,₄ is edge-transitive with 2 vertex orbits.",
            relatedIds = listOf("orbit", "automorphism_group", "hypercube", "petersen_graph"),
            visualizerPresetId = "q3"
        ),
        GlossaryEntry(
            id = "asymmetric_graph",
            title = "Asymmetric (Rigid) Graph",
            symbol = "Aut(G) = {id}",
            category = GlossaryCategory.GROUPS,
            shortSummary = "A graph with no non-trivial symmetries whatsoever.",
            formalDefinition = "G is asymmetric (or rigid) if Aut(G) = {id}, i.e., |Aut(G)| = 1.",
            intuition = "Surprisingly, Erdős and Rényi proved that almost ALL large finite graphs are asymmetric! Every vertex in a rigid graph has its own singleton orbit.",
            keyProperties = listOf(
                "No non-trivial asymmetric graph exists on 2, 3, 4, or 5 vertices.",
                "Smallest non-trivial asymmetric graph has 6 vertices; smallest asymmetric tree has 7 vertices (T₇).",
                "For any rigid C₄- and diamond-free connected G with n ≠ 2k, Fₖ(G) is also rigid!"
            ),
            example = "The 7-vertex tree T₇ (branches of lengths 1, 2, 3) has |Aut(T₇)| = 1.",
            relatedIds = listOf("automorphism_group", "tree", "orbit"),
            visualizerPresetId = "rigid_tree"
        ),
        GlossaryEntry(
            id = "dihedral_group",
            title = "Dihedral & Symmetric Groups",
            symbol = "Dₙ, Sₙ",
            category = GlossaryCategory.GROUPS,
            shortSummary = "Symmetry groups of regular n-gons (Dₙ) and all permutations on n elements (Sₙ).",
            formalDefinition = "Dₙ (order 2n) is generated by an n-fold rotation r and a reflection s with rⁿ = s² = id and srs = r⁻¹. Sₙ (order n!) is the group of all bijections on {1, …, n}.",
            intuition = "Dₙ = Aut(Cₙ) captures rigid polygon symmetries; Sₙ = Aut(Kₙ) captures unconstrained permutations where every bijection preserves adjacency.",
            keyProperties = listOf(
                "Dₙ is non-abelian for all n ≥ 3; Sₙ is non-abelian for all n ≥ 3.",
                "D₃ ≅ S₃ (order 6), while D₄ (order 8) is a proper subgroup of S₄ (order 24).",
                "Explore their full multiplication tables in the Group Lab!"
            ),
            example = "Aut(C₅) ≅ D₅ (order 10); Aut(K₄) ≅ S₄ (order 24); Aut(Petersen) ≅ S₅ (order 120).",
            relatedIds = listOf("automorphism_group", "cayley_table", "complete_graph", "path"),
            visualizerPresetId = "c5"
        ),
        GlossaryEntry(
            id = "cayley_table",
            title = "Cayley (Multiplication) Table",
            symbol = "(φ, ψ) ↦ φ ∘ ψ",
            category = GlossaryCategory.GROUPS,
            shortSummary = "Grid displaying every pairwise composition in a finite group.",
            formalDefinition = "For a finite group G = {g₁, …, gₘ}, its Cayley table is the m × m matrix whose (i, j) entry is gᵢ ∘ gⱼ.",
            intuition = "Every row and column is a permutation of the group (a Latin square). The table is symmetric across its main diagonal if and only if the group is abelian!",
            keyProperties = listOf(
                "Abelian test: table is symmetric across the diagonal iff φ ∘ ψ = ψ ∘ φ for all φ, ψ.",
                "Inspect live Cayley tables and non-commuting pairs in the Group Lab tab."
            ),
            example = "Aut(Diamond) ≅ ℤ₂ × ℤ₂ has a symmetric 4×4 Cayley table, while Aut(C₄) ≅ D₄ has an asymmetric 8×8 table.",
            relatedIds = listOf("automorphism_group", "dihedral_group", "permutation_order"),
            visualizerPresetId = "diamond"
        )
    )
    // endregion

    // region 6. TOKEN GRAPHS (Directly reflecting the user's research notes!)
    private val tokenEntries = listOf(
        GlossaryEntry(
            id = "token_graph",
            title = "Token Graph",
            symbol = "Fₖ(G)",
            category = GlossaryCategory.TOKEN,
            shortSummary = "State graph of k indistinguishable tokens sliding along edges of G.",
            formalDefinition = "For a graph G of order n and 1 ≤ k ≤ n − 1, the k-token graph Fₖ(G) has vertex set V(Fₖ(G)) = binom(V(G), k) and edge set E(Fₖ(G)) = { {A, B} | A △ B ∈ E(G) }.",
            intuition = "Place k indistinguishable tokens on distinct vertices of G (at most one per vertex). Each vertex of Fₖ(G) is a configuration, and an edge slides one token along an edge of G to an unoccupied neighbor.",
            keyProperties = listOf(
                "Order: |V(Fₖ(G))| = binom(n, k).",
                "Degree of A in Fₖ(G) equals the edge boundary size |E_G(A, V(G) \\ A)|.",
                "F₁(G) ≅ G and F_{n−1}(G) ≅ G.",
                "Also known as the k-th symmetric power of G (introduced by Fabila-Monroy et al., 2012)."
            ),
            example = "F₂(C₄) has binom(4, 2) = 6 vertices and is isomorphic to K₂,₄.",
            relatedIds = listOf("symmetric_difference_adj", "induced_automorphism", "complement_isomorphism", "counterexample_c4"),
            tokenLabPresetId = "c4",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "symmetric_difference_adj",
            title = "Symmetric Difference Adjacency",
            symbol = "A △ B = {a, b} ∈ E(G)",
            category = GlossaryCategory.TOKEN,
            shortSummary = "Exact condition for two k-token configurations to be adjacent in Fₖ(G).",
            formalDefinition = "A ~ B in Fₖ(G) iff A △ B = (A \\ B) ∪ (B \\ A) = {a, b} where ab ∈ E(G). Equivalently, B = (A \\ {a}) ∪ {b} for some a ∈ A, b ∈ N_G(a) \\ A.",
            intuition = "Exactly one vertex leaves A (token departs from a) and one adjacent unoccupied vertex enters (token arrives at b). All other k − 1 tokens stay put.",
            keyProperties = listOf(
                "Any bijection φ on V(G) satisfies φ[A] △ φ[B] = φ[A △ B].",
                "Complement also preserves symmetric difference: (V \\ A) △ (V \\ B) = A △ B!"
            ),
            example = "In F₂(C₄), {1, 2} △ {2, 3} = {1, 3} ∉ E(C₄) (not adjacent!), whereas {1, 2} △ {1, 3} = {2, 3} ∈ E(C₄) (adjacent!).",
            relatedIds = listOf("token_graph", "induced_automorphism", "complement_automorphism", "edge_boundary"),
            tokenLabPresetId = "c4",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "induced_automorphism",
            title = "Induced Automorphism",
            symbol = "ι : Aut(G) ↪ Aut(Fₖ(G))",
            category = GlossaryCategory.TOKEN,
            shortSummary = "Natural embedding of base-graph symmetries into symmetries of Fₖ(G).",
            formalDefinition = "For φ ∈ Aut(G), define ι(φ) : V(Fₖ(G)) → V(Fₖ(G)) by ι(φ)(A) = φ[A] = { φ(v) | v ∈ A }. For 1 ≤ k ≤ n − 1, ι is an injective group homomorphism.",
            intuition = "Moving every token according to a symmetry φ of G respects token slides because φ[A] △ φ[B] = φ[A △ B]. Injectivity holds because for any φ ≠ ψ, pick v with φ(v) ≠ ψ(v) and u = φ⁻¹(ψ(v)) ≠ v; any k-subset A containing v but not u separates ι(φ)(A) from ι(ψ)(A).",
            keyProperties = listOf(
                "ι(φ ∘ ψ) = ι(φ) ∘ ι(ψ) and ι is injective for all 1 ≤ k ≤ n − 1.",
                "Central research question: When is ι(Aut(G)) (plus c if n = 2k) ALL of Aut(Fₖ(G))?"
            ),
            example = "In F₂(C₅), all 10 automorphisms of F₂(C₅) are induced by D₅ = Aut(C₅).",
            relatedIds = listOf("token_graph", "complement_automorphism", "counterexample_c4", "fabila_monroy_theorem"),
            tokenLabPresetId = "c5",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "complement_isomorphism",
            title = "Complement Isomorphism",
            symbol = "Fₖ(G) ≅ F_{n−k}(G)",
            category = GlossaryCategory.TOKEN,
            shortSummary = "Tracking k tokens is structurally identical to tracking the n − k empty holes!",
            formalDefinition = "The map A ↦ V(G) \\ A is a graph isomorphism from Fₖ(G) onto F_{n−k}(G).",
            intuition = "Sliding a token from a to empty vertex b is the exact same move as sliding a 'hole' from b to a! Algebraically, (V \\ A) △ (V \\ B) = A △ B.",
            keyProperties = listOf(
                "Reduces the study of Fₖ(G) to 1 ≤ k ≤ ⌊n/2⌋.",
                "When n = 2k, this isomorphism maps Fₖ(G) onto ITSELF, becoming the complement automorphism c!"
            ),
            example = "For G of order 5, F₂(G) ≅ F₃(G) (both have 10 vertices) and F₁(G) ≅ F₄(G) ≅ G.",
            relatedIds = listOf("token_graph", "complement_automorphism", "isomorphism"),
            tokenLabPresetId = "c5",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "complement_automorphism",
            title = "Complement Automorphism",
            symbol = "c(A) = V(G) \\ A",
            category = GlossaryCategory.TOKEN,
            shortSummary = "Extra order-2 symmetry of Fₖ(G) whenever n = 2k.",
            formalDefinition = "When n = |V(G)| = 2k, c(A) = V(G) \\ A defines an involution c ∈ Aut(Fₖ(G)). It commutes with every ι(φ), and for n ≥ 4 we have c ∉ ι(Aut(G)), yielding Aut(G) × ℤ₂ ↪ Aut(Fₖ(G)).",
            intuition = "Why isn't c induced for n ≥ 4 (k ≥ 2)? If c = ι(φ), pick v with φ(v) ≠ v and any configuration A containing BOTH v and φ(v). Then φ(v) ∈ ι(φ)(A) = V \\ A, contradicting φ(v) ∈ A! Notice the proof needs k ≥ 2 tokens, hence n ≥ 4.",
            keyProperties = listOf(
                "c² = id and c ∘ ι(φ) = ι(φ) ∘ c for all φ ∈ Aut(G).",
                "For n = 2k ≥ 4, ⟨ι(Aut(G)), c⟩ ≅ Aut(G) × ℤ₂.",
                "Explore c highlighted in Cobalt inside the Token Lab for P₄, C₄, K₄, or Diamond!"
            ),
            example = "In F₂(P₄), |Aut(P₄)| = 2, and adding c yields Aut(F₂(P₄)) ≅ ℤ₂ × ℤ₂ of order 4.",
            relatedIds = listOf("complement_isomorphism", "induced_automorphism", "counterexample_c4", "ibarra_rivera"),
            tokenLabPresetId = "p4",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "counterexample_c4",
            title = "Counterexample: F₂(C₄) ≅ K₂,₄",
            symbol = "|Aut| = 48 > 16",
            category = GlossaryCategory.TOKEN,
            shortSummary = "Classic example where Aut(F₂(G)) is strictly larger than Aut(G) × ℤ₂.",
            formalDefinition = "In F₂(C₄), the 2 diagonal subsets {1, 3}, {2, 4} have degree 4 and are adjacent to all 4 edge subsets {1, 2}, {2, 3}, {3, 4}, {1, 4} (degree 2). Thus F₂(C₄) ≅ K₂,₄, giving |Aut(F₂(C₄))| = 2 · 4! = 48, whereas |Aut(C₄) × ℤ₂| = 8 · 2 = 16.",
            intuition = "Swapping {1, 2} ↔ {2, 3} while fixing all other 4 configurations is a valid automorphism of F₂(C₄), yet it cannot come from any symmetry of C₄ or c! (Note: Ibarra–Rivera mistakenly reported order 16 here.)",
            keyProperties = listOf(
                "16 automorphisms lie in ⟨ι(D₄), c⟩ (8 induced + 8 complement-induced).",
                "32 automorphisms are genuinely NON-INDUCED!",
                "Open F₂(C₄) in the Token Lab right now to inspect and animate all 48 automorphisms!"
            ),
            example = "The transposition ({12} {23}) fixes {13}, {24}, {34}, {14} and is non-induced.",
            relatedIds = listOf("token_graph", "induced_automorphism", "complement_automorphism", "fabila_monroy_theorem"),
            tokenLabPresetId = "c4",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "ibarra_rivera",
            title = "Ibarra–Rivera Results",
            symbol = "Cₙ, Pₙ, Sₙ, Fans, Wheels",
            category = GlossaryCategory.TOKEN,
            shortSummary = "Foundational results determining Aut(Fₖ(G)) for classical graph families.",
            formalDefinition = "Ibarra & Rivera proved: (1) For k = 2, Aut(F₂(G)) ≅ Aut(G) for Cₙ (n ≠ 4), stars, fans, and wheels of order ≥ 5; (2) For paths Pₙ, Aut(Fₖ(Pₙ)) ≅ Aut(Pₙ) ≅ ℤ₂ when n ≠ 2k, and Aut(Pₙ) × ℤ₂ when n = 2k.",
            intuition = "Their proofs rely on the Orbit–Stabilizer Theorem (picking a vertex distinguished by degree) and the exact distance formula d(A, B) = ∑|aᵢ − bᵢ| in Fₖ(Pₙ). For fans and wheels with k ≥ 3, full resolution remains open!",
            keyProperties = listOf(
                "Distance in Fₖ(Pₙ) for sorted subsets: d(A, B) = ∑_{i=1}^k |aᵢ − bᵢ|.",
                "Condition n ≠ 2k enters only where equal distances would force n − k = k.",
                "Their conjectures on cycles, stars, and paths were later unified by Fabila-Monroy & Trujillo-Negrete."
            ),
            example = "Compare F₂(P₄) (n = 2k, order 4) vs F₂(C₅) (n ≠ 2k, order 10) in the Token Lab.",
            relatedIds = listOf("orbit_stabilizer", "distance", "fabila_monroy_theorem", "wheel_graph"),
            tokenLabPresetId = "w5",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "fabila_monroy_theorem",
            title = "Fabila-Monroy & Trujillo-Negrete Theorem",
            symbol = "No ind. C₄ or Diamond",
            category = GlossaryCategory.TOKEN,
            shortSummary = "General sufficient condition guaranteeing no exotic automorphisms in Fₖ(G).",
            formalDefinition = "If G is a connected graph containing neither an induced C₄ nor an induced diamond (K₄ − e), then Aut(Fₖ(G)) ≅ Aut(G) when n ≠ 2k, and Aut(Fₖ(G)) ≅ Aut(G) × ℤ₂ when n = 2k (n ≥ 4).",
            intuition = "Without induced C₄ or diamond in G, every induced 4-cycle of Fₖ(G) MUST come from two disjoint edges of G. This canonically labels edges of Fₖ(G) by edges of G, allowing full reconstruction of G and forcing every automorphism to be minimal!",
            keyProperties = listOf(
                "Resolves Ibarra–Rivera's conjectures for all cycles Cₙ (n ≥ 5), stars, trees, and paths.",
                "Explains why C₄ and Diamond (K₄−e) are the minimal obstructions.",
                "Our Visualizer & Token Lab automatically test your graph for both obstructions!"
            ),
            example = "C₅, P₄, Stars, Asymmetric Tree T₇, and Petersen are all C₄- and diamond-free.",
            relatedIds = listOf("induced_4cycles_token", "induced_subgraph", "diamond_graph", "counterexample_c4"),
            tokenLabPresetId = "diamond",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "induced_4cycles_token",
            title = "Induced 4-Cycles in Fₖ(G)",
            symbol = "C₄ ⊆_{ind} Fₖ(G)",
            category = GlossaryCategory.TOKEN,
            shortSummary = "Classification of how every induced 4-cycle inside a token graph arises.",
            formalDefinition = "Every induced 4-cycle in Fₖ(G) arises from one of exactly three sources in G: (1) two disjoint edges (a 2-matching, always present), (2) an induced C₄ in G, or (3) an induced diamond (K₄ − e) in G.",
            intuition = "When two tokens slide across two disjoint edges, the moves commute like K₂ □ K₂ = C₄. Eliminating induced C₄ and diamond from G eliminates the 'ambiguous' 4-cycles, locking the edge-labeling rigid.",
            keyProperties = listOf(
                "Key structural lemma behind Fabila-Monroy & Trujillo-Negrete.",
                "Parallels how triangles/cliques in L(G) allow reconstructing G from its line graph."
            ),
            example = "Test Diamond (K₄−e) vs C₅ in the Token Lab to compare their induced 4-cycle structure.",
            relatedIds = listOf("fabila_monroy_theorem", "matching", "cartesian_product", "diamond_graph"),
            tokenLabPresetId = "diamond",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "johnson_graph",
            title = "Johnson Graph",
            symbol = "J(n, k) = Fₖ(Kₙ)",
            category = GlossaryCategory.TOKEN,
            shortSummary = "Token graph of the complete graph Kₙ: k-subsets adjacent if they intersect in k−1 elements.",
            formalDefinition = "J(n, k) has vertices binom([n], k) with A ~ B iff |A ∩ B| = k − 1 (equivalently |A △ B| = 2). Thus J(n, k) = Fₖ(Kₙ).",
            intuition = "Since every pair of distinct vertices is an edge in Kₙ, sliding a token along any edge simply swaps any one element of A for any element outside A!",
            keyProperties = listOf(
                "Aut(J(n, k)) ≅ Sₙ for n ≠ 2k, and Sₙ × ℤ₂ for n = 2k ≥ 4.",
                "J(4, 2) = F₂(K₄) is the octahedron graph (order 6, 4-regular, |Aut| = 48 = 24 × 2)!",
                "Strongly regular when k = 2."
            ),
            example = "Open K₄ with k = 2 in the Token Lab to explore the octahedron J(4, 2) = F₂(K₄)!",
            relatedIds = listOf("token_graph", "complete_graph", "complement_automorphism"),
            tokenLabPresetId = "k4",
            tokenLabK = 2
        )
    )
    // endregion

    // region 7. CANONICAL FAMILIES
    private val familyEntries = listOf(
        GlossaryEntry(
            id = "complete_graph",
            title = "Complete Graph",
            symbol = "Kₙ",
            category = GlossaryCategory.FAMILY,
            shortSummary = "Graph of order n in which every pair of distinct vertices is adjacent.",
            formalDefinition = "Kₙ = (V, [V]²) with |V| = n and |E| = n(n−1)/2.",
            intuition = "Maximal edge density and maximal symmetry: every single permutation of vertices is an automorphism.",
            keyProperties = listOf(
                "Aut(Kₙ) ≅ Sₙ of order n!.",
                "Token graph Fₖ(Kₙ) is the Johnson graph J(n, k).",
                "Contains no induced C₄ or induced diamond (every 4-subset induces K₄!)."
            ),
            example = "K₄ has 4 vertices, 6 edges, and |Aut(K₄)| = 24.",
            relatedIds = listOf("dihedral_group", "johnson_graph", "simple_graph_quotient"),
            visualizerPresetId = "k4",
            tokenLabPresetId = "k4",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "diamond_graph",
            title = "Diamond Graph",
            symbol = "K₄ − e",
            category = GlossaryCategory.FAMILY,
            shortSummary = "Complete graph K₄ missing a single edge; key obstruction in token graph theory.",
            formalDefinition = "The diamond graph has 4 vertices and 5 edges (two triangles glued along a common chord).",
            intuition = "Has 2 orbits ({degree-3 vertices}, {degree-2 vertices}) and abelian group Aut(K₄−e) ≅ ℤ₂ × ℤ₂ (Klein four-group V₄). Despite its small size, it is one of the two forbidden induced subgraphs in Fabila-Monroy & Trujillo-Negrete.",
            keyProperties = listOf(
                "Aut(K₄ − e) ≅ ℤ₂ × ℤ₂ (order 4, abelian).",
                "Its two degree-2 tips are non-adjacent twins (N(1) = N(3) = {2, 4}).",
                "Check F₂(K₄ − e) in the Token Lab to compare with F₂(C₄)!"
            ),
            example = "In F₂(Diamond), n = 4 = 2k, so complement c adds a factor of 2 (and let the Token Lab check if extra symmetries appear!).",
            relatedIds = listOf("fabila_monroy_theorem", "induced_4cycles_token", "twins", "cayley_table"),
            visualizerPresetId = "diamond",
            tokenLabPresetId = "diamond",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "star_graph",
            title = "Star Graph",
            symbol = "Sₙ = K₁,ₙ₋₁",
            category = GlossaryCategory.FAMILY,
            shortSummary = "A tree with one universal center connected to n − 1 leaves.",
            formalDefinition = "Sₙ = K₁,ₙ₋₁ has 1 vertex of degree n − 1 and n − 1 vertices of degree 1.",
            intuition = "The center must be fixed by every automorphism (for n ≥ 3), while all leaves can be permuted arbitrarily.",
            keyProperties = listOf(
                "Aut(Sₙ) ≅ S_{n−1} for n ≥ 3.",
                "Free of induced C₄ and diamond (it is a tree!).",
                "By Ibarra–Rivera & Fabila-Monroy, Aut(Fₖ(Sₙ)) ≅ S_{n−1} (or × ℤ₂ if n = 2k)."
            ),
            example = "S₅ = K₁,₄ has |Aut(S₅)| = 4! = 24.",
            relatedIds = listOf("tree", "bipartite_graph", "degree", "ibarra_rivera"),
            visualizerPresetId = "s5",
            tokenLabPresetId = "s5",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "wheel_graph",
            title = "Wheel & Fan Graphs",
            symbol = "Wₙ, F₁,ₘ",
            category = GlossaryCategory.FAMILY,
            shortSummary = "A hub vertex joined to every vertex of a cycle Cₙ₋₁ (Wheel) or path Pₘ (Fan).",
            formalDefinition = "Wₙ = Cₙ₋₁ + K₁ (order n ≥ 4); Fan F₁,ₘ = Pₘ + K₁ (order m + 1).",
            intuition = "Both families are rich in induced diamonds and (for W₅) induced C₄! Ibarra–Rivera proved Aut(F₂(G)) ≅ Aut(G) for order ≥ 5, while k ≥ 3 remains an open problem noted in your research notes.",
            keyProperties = listOf(
                "Aut(Wₙ) ≅ D_{n−1} for n ≥ 5 (hub is uniquely fixed by degree n − 1).",
                "Aut(F₁,ₘ) ≅ ℤ₂ for m ≥ 4 (single bilateral reflection).",
                "Open research frontier: Aut(Fₖ(Wₙ)) and Aut(Fₖ(F₁,ₘ)) for k ≥ 3!"
            ),
            example = "In W₅, hub has degree 4 and rim vertices have degree 3, giving Aut(W₅) ≅ D₄ (order 8).",
            relatedIds = listOf("ibarra_rivera", "orbit_stabilizer", "diamond_graph"),
            visualizerPresetId = "w5",
            tokenLabPresetId = "w5",
            tokenLabK = 2
        ),
        GlossaryEntry(
            id = "hypercube",
            title = "d-Dimensional Hypercube",
            symbol = "Q_d",
            category = GlossaryCategory.FAMILY,
            shortSummary = "Graph of binary strings of length d adjacent when differing in exactly one bit.",
            formalDefinition = "V(Q_d) = {0, 1}^d, with x ~ y iff their Hamming distance is 1. Equivalently Q_d = K₂ □ … □ K₂ (d factors).",
            intuition = "A cube's symmetries combine permuting the d coordinates (S_d) with flipping any subset of bits (ℤ₂^d), yielding the hyperoctahedral group B_d of order 2^d · d!.",
            keyProperties = listOf(
                "|V(Q_d)| = 2^d, |E(Q_d)| = d · 2^{d−1}, d-regular and bipartite.",
                "|Aut(Q_d)| = 2^d · d! (for Q₃, |Aut(Q₃)| = 8 · 6 = 48).",
                "Vertex-transitive and edge-transitive."
            ),
            example = "Q₃ has 8 vertices, 12 edges, diameter 3, and 48 automorphisms.",
            relatedIds = listOf("cartesian_product", "bipartite_graph", "vertex_transitive", "connectivity"),
            visualizerPresetId = "q3"
        ),
        GlossaryEntry(
            id = "petersen_graph",
            title = "Petersen Graph",
            symbol = "KG(5, 2)",
            category = GlossaryCategory.FAMILY,
            shortSummary = "Iconic 10-vertex, 3-regular graph of girth 5 with symmetry group S₅.",
            formalDefinition = "Vertices are the 10 two-element subsets of {1, 2, 3, 4, 5}, with A ~ B iff A ∩ B = ∅ (the Kneser graph KG(5, 2), complement of the Johnson graph J(5, 2) = L(K₅)).",
            intuition = "Notice how it ties straight into token graphs: Petersen = complement of F₂(K₅)! Since Aut(G) = Aut(Ḡ), Aut(Petersen) = Aut(J(5, 2)) ≅ S₅ (order 120).",
            keyProperties = listOf(
                "10 vertices, 15 edges, 3-regular, diameter 2, girth 5.",
                "Aut(Petersen) ≅ S₅ (order 120), vertex- and edge-transitive.",
                "Contains NO triangles, NO induced C₄, and NO induced diamonds!"
            ),
            example = "Load Petersen in the Visualizer to explore all 120 symmetries of S₅ in real time.",
            relatedIds = listOf("johnson_graph", "complement_graph", "vertex_transitive", "graph_minor"),
            visualizerPresetId = "petersen"
        )
    )
    // endregion
}
