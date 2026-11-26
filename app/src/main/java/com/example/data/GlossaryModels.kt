package com.example.data

enum class GlossaryCategory(val label: String, val badge: String) {
    VERTEX("Vertex", "VERTEX"),
    EDGE("Edge", "EDGE"),
    GRAPH("Graph & Subgraph", "GRAPH"),
    MAPS("Maps & Invariants", "MAPS"),
    GROUPS("Automorphisms & Groups", "GROUPS"),
    TOKEN("Token Graphs Fₖ(G)", "TOKEN"),
    FAMILY("Canonical Families", "FAMILY")
}

data class GlossaryEntry(
    val id: String,
    val title: String,
    val symbol: String,
    val category: GlossaryCategory,
    val shortSummary: String,
    val formalDefinition: String,
    val intuition: String,
    val keyProperties: List<String>,
    val example: String,
    val relatedIds: List<String>,
    val visualizerPresetId: String? = null,
    val tokenLabPresetId: String? = null,
    val tokenLabK: Int? = null
)
