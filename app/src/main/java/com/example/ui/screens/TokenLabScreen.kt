package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.TokenGraphEngine
import com.example.model.GraphEdge
import com.example.model.PresetGraphs
import com.example.model.TokenAutomorphismClass
import com.example.ui.components.InteractiveGraphCanvas
import com.example.ui.theme.LocalMathColors
import com.example.ui.theme.MathMonoStyle
import com.example.viewmodel.AutomorphUiState
import com.example.viewmodel.TokenAutFilter

private val tokenFriendlyPresetIds = listOf("c4", "diamond", "p4", "k4", "c5", "k23", "s5", "w5", "fan4", "house", "c6")

@Composable
fun TokenLabScreen(
    state: AutomorphUiState,
    onSelectBasePreset: (String) -> Unit,
    onSelectK: (Int) -> Unit,
    onApplyDuality: () -> Unit,
    onSelectTokenVertex: (Int) -> Unit,
    onSelectFilter: (TokenAutFilter) -> Unit,
    onSelectTokenAut: (Int) -> Unit,
    onReplayAnimation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val mathColors = LocalMathColors.current
    val baseGraph = state.tokenBaseGraph
    val analysis = state.tokenAnalysis

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header & Base Graph Picker
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Token Graph Lab Fₖ(G)",
                    style = MaterialTheme.typography.headlineSmall
                )
                if (baseGraph.order >= 3 && state.tokenK != baseGraph.order - state.tokenK) {
                    OutlinedButton(
                        onClick = onApplyDuality,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("complement_duality_button")
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Apply complement duality", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "F${TokenGraphEngine.subscriptDigit(state.tokenK)} ≅ F${TokenGraphEngine.subscriptDigit(baseGraph.order - state.tokenK)}",
                            style = MathMonoStyle
                        )
                    }
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("token_base_preset_row")
            ) {
                val presets = tokenFriendlyPresetIds.map { PresetGraphs.byId(it) }
                items(presets, key = { it.id }) { preset ->
                    FilterChip(
                        selected = baseGraph.id == preset.id,
                        onClick = { onSelectBasePreset(preset.id) },
                        label = {
                            Text("${preset.symbol} ${preset.name}", style = MaterialTheme.typography.labelMedium)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colorScheme.primary,
                            selectedLabelColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("token_preset_${preset.id}")
                    )
                }
            }

            // Token count k chips
            val maxK = (baseGraph.order - 1).coerceAtLeast(1)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Tokens k:",
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((1..maxK).toList()) { candidateK ->
                        val count = TokenGraphEngine.binomial(baseGraph.order, candidateK)
                        val enabled = count <= TokenGraphEngine.MAX_TOKEN_VERTICES
                        FilterChip(
                            selected = state.tokenK == candidateK,
                            enabled = enabled,
                            onClick = { onSelectK(candidateK) },
                            label = {
                                Text(
                                    text = "k=$candidateK ($count)",
                                    style = MathMonoStyle
                                )
                            },
                            modifier = Modifier.testTag("token_k_chip_$candidateK")
                        )
                    }
                }
            }
        }

        if (state.isComputingToken) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Column
        }

        if (state.tokenErrorMessage != null || analysis == null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.tokenErrorMessage ?: "Select a graph with 2–9 vertices to construct Fₖ(G).",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
            return@Column
        }

        val tokenGraph = analysis.tokenGraph
        val activeEntry = analysis.entries.getOrNull(state.selectedTokenAutIndex)
            ?: analysis.entries.firstOrNull()

        val selectedTokenVertex = tokenGraph.vertices.firstOrNull { it.id == state.selectedTokenVertexId }
            ?: tokenGraph.vertices.firstOrNull()
        val activeTokensOnBase = selectedTokenVertex?.tokenSubset.orEmpty()
        val baseLabelLookup = remember(baseGraph) { baseGraph.vertices.associate { it.id to it.label } }
        val tokenLabelLookup = remember(tokenGraph) { tokenGraph.vertices.associate { it.id to it.label } }

        // Valid 1-step token slide edges E(A, V \ A) on base graph G
        val validSlideEdges = remember(baseGraph, activeTokensOnBase) {
            baseGraph.edges.filter { e ->
                (e.u in activeTokensOnBase) xor (e.v in activeTokensOnBase)
            }.toSet()
        }

        // Neighbors of selected configuration A in F_k(G)
        val tokenNeighbors = remember(tokenGraph, selectedTokenVertex) {
            selectedTokenVertex?.let { tokenGraph.neighbors(it.id) }.orEmpty()
        }

        val activeAccent = when (activeEntry?.classification) {
            TokenAutomorphismClass.INDUCED -> colorScheme.tertiary
            TokenAutomorphismClass.COMPLEMENT_INDUCED -> colorScheme.primary
            TokenAutomorphismClass.NON_INDUCED -> mathColors.exoticViolet
            null -> colorScheme.secondary
        }

        // 2. Automorphism Equality Status & Metric Triad
        val equalityBreaks = analysis.nonInducedCount > 0 ||
            (analysis.tokenGroup.truncated && analysis.tokenGroup.groupOrder > analysis.expectedMinimalOrder)

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (equalityBreaks) {
                    mathColors.exoticVioletContainer.copy(alpha = 0.55f)
                } else {
                    colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                }
            ),
            border = BorderStroke(
                1.dp,
                if (equalityBreaks) mathColors.exoticViolet.copy(alpha = 0.55f)
                else colorScheme.tertiary.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TokenStatTile(
                        title = "|Aut(${baseGraph.symbol})|",
                        value = "${analysis.baseGroup.groupOrder}",
                        subtitle = analysis.baseGroup.groupName,
                        modifier = Modifier.weight(1f)
                    )
                    TokenStatTile(
                        title = if (analysis.hasComplementAutomorphism) "|Aut(G)×ℤ₂|" else "|ι(Aut(G))|",
                        value = "${analysis.expectedMinimalOrder}",
                        subtitle = if (analysis.hasComplementAutomorphism) "with c" else "induced only",
                        modifier = Modifier.weight(1f)
                    )
                    TokenStatTile(
                        title = "|Aut(${tokenGraph.symbol})|",
                        value = if (analysis.tokenGroup.truncated) "≥${analysis.tokenGroup.groupOrder}" else "${analysis.tokenGroup.groupOrder}",
                        subtitle = if (equalityBreaks) "+${analysis.nonInducedCount} exotic!" else "exact match",
                        highlightColor = if (equalityBreaks) mathColors.exoticViolet else colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }

                val spec = mathColors.spec
                val totalAut = analysis.tokenGroup.groupOrder.coerceAtLeast(1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    com.example.ui.components.GrimoireGaugeBar(
                        label = "Minimal Subgroup",
                        valueText = "${analysis.expectedMinimalOrder}",
                        fraction = analysis.expectedMinimalOrder.toFloat() / totalAut.toFloat(),
                        fillColor = spec.accent,
                        modifier = Modifier.weight(1f)
                    )
                    com.example.ui.components.GrimoireGaugeBar(
                        label = "Non-Induced",
                        valueText = "${analysis.nonInducedCount}",
                        fraction = analysis.nonInducedCount.toFloat() / totalAut.toFloat(),
                        fillColor = spec.exotic,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (equalityBreaks) Icons.Outlined.AutoAwesome else Icons.Outlined.CheckCircle,
                        contentDescription = "Theorem result",
                        tint = if (equalityBreaks) mathColors.exoticViolet else colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = analysis.theoremSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurface
                    )
                }
            }
        }

        // 3. Synchronized Dual Canvas: Base Graph G & Token Graph F_k(G)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val sideBySide = maxWidth >= 680.dp
            if (sideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BaseTokenCanvasCard(
                        baseGraph = baseGraph,
                        activeTokens = activeTokensOnBase,
                        validSlideEdges = validSlideEdges,
                        baseLabelLookup = baseLabelLookup,
                        sourceBaseAut = activeEntry?.sourceBaseAutomorphism,
                        animationTrigger = state.tokenAnimationTrigger,
                        accentColor = activeAccent,
                        modifier = Modifier.weight(1f)
                    )
                    TokenGraphCanvasCard(
                        tokenGraph = tokenGraph,
                        selectedTokenId = selectedTokenVertex?.id,
                        neighborIds = tokenNeighbors,
                        activeEntry = activeEntry,
                        animationTrigger = state.tokenAnimationTrigger,
                        accentColor = activeAccent,
                        onSelectTokenVertex = onSelectTokenVertex,
                        onReplay = onReplayAnimation,
                        modifier = Modifier.weight(1.25f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TokenGraphCanvasCard(
                        tokenGraph = tokenGraph,
                        selectedTokenId = selectedTokenVertex?.id,
                        neighborIds = tokenNeighbors,
                        activeEntry = activeEntry,
                        animationTrigger = state.tokenAnimationTrigger,
                        accentColor = activeAccent,
                        onSelectTokenVertex = onSelectTokenVertex,
                        onReplay = onReplayAnimation,
                        modifier = Modifier.fillMaxWidth()
                    )
                    BaseTokenCanvasCard(
                        baseGraph = baseGraph,
                        activeTokens = activeTokensOnBase,
                        validSlideEdges = validSlideEdges,
                        baseLabelLookup = baseLabelLookup,
                        sourceBaseAut = activeEntry?.sourceBaseAutomorphism,
                        animationTrigger = state.tokenAnimationTrigger,
                        accentColor = activeAccent,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 4. Filterable Automorphism Classifier for Aut(F_k(G))
        Card(
            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, colorScheme.outline),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aut(${tokenGraph.symbol}) Classifier",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (activeEntry != null) {
                        val badgeLabel = when (activeEntry.classification) {
                            TokenAutomorphismClass.INDUCED -> "Induced ι(φ)"
                            TokenAutomorphismClass.COMPLEMENT_INDUCED -> "c ∘ ι(φ)"
                            TokenAutomorphismClass.NON_INDUCED -> "Non-Induced!"
                        }
                        MetricBadge(
                            text = badgeLabel,
                            bg = activeAccent.copy(alpha = 0.16f),
                            fg = activeAccent
                        )
                    }
                }

                // Active automorphism algebraic breakdown
                if (activeEntry != null) {
                    val tokenCycle = activeEntry.permutation.toCycleNotation { tokenLabelLookup[it] ?: it.toString() }
                    Surface(
                        color = colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Φ = $tokenCycle  (ord = ${activeEntry.permutation.order()})",
                                style = MathMonoStyle,
                                color = activeAccent,
                                fontWeight = FontWeight.Bold
                            )
                            val originLine = when (activeEntry.classification) {
                                TokenAutomorphismClass.INDUCED -> {
                                    val src = activeEntry.sourceBaseAutomorphism
                                        ?.toCycleNotation { baseLabelLookup[it] ?: it.toString() } ?: "id"
                                    "Induced directly by base symmetry φ = $src ∈ Aut(${baseGraph.symbol})."
                                }
                                TokenAutomorphismClass.COMPLEMENT_INDUCED -> {
                                    val src = activeEntry.sourceBaseAutomorphism
                                        ?.toCycleNotation { baseLabelLookup[it] ?: it.toString() } ?: "id"
                                    "Complement c(A) = V \\ A composed with ι($src) (exists because n = 2k)."
                                }
                                TokenAutomorphismClass.NON_INDUCED -> {
                                    "Exotic! No φ ∈ Aut(${baseGraph.symbol}) or complement c can produce this permutation of configurations."
                                }
                            }
                            Text(
                                text = originLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Filter chips by class
                val inducedCount = analysis.entries.count { it.classification == TokenAutomorphismClass.INDUCED }
                val compCount = analysis.entries.count { it.classification == TokenAutomorphismClass.COMPLEMENT_INDUCED }
                val nonIndCount = analysis.nonInducedCount

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TokenAutFilter.entries) { filter ->
                        val count = when (filter) {
                            TokenAutFilter.ALL -> analysis.entries.size
                            TokenAutFilter.INDUCED -> inducedCount
                            TokenAutFilter.COMPLEMENT -> compCount
                            TokenAutFilter.NON_INDUCED -> nonIndCount
                        }
                        FilterChip(
                            selected = state.tokenAutFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = { Text("${filter.label} ($count)", style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("token_filter_${filter.name.lowercase()}")
                        )
                    }
                }

                val filtered = remember(analysis.entries, state.tokenAutFilter) {
                    when (state.tokenAutFilter) {
                        TokenAutFilter.ALL -> analysis.entries
                        TokenAutFilter.INDUCED -> analysis.entries.filter { it.classification == TokenAutomorphismClass.INDUCED }
                        TokenAutFilter.COMPLEMENT -> analysis.entries.filter { it.classification == TokenAutomorphismClass.COMPLEMENT_INDUCED }
                        TokenAutFilter.NON_INDUCED -> analysis.entries.filter { it.classification == TokenAutomorphismClass.NON_INDUCED }
                    }
                }

                if (filtered.isEmpty()) {
                    Text(
                        text = "No automorphisms in this category for ${tokenGraph.symbol}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("token_aut_chips_row")
                    ) {
                        items(filtered, key = { it.index }) { entry ->
                            val chipColor = when (entry.classification) {
                                TokenAutomorphismClass.INDUCED -> colorScheme.tertiary
                                TokenAutomorphismClass.COMPLEMENT_INDUCED -> colorScheme.primary
                                TokenAutomorphismClass.NON_INDUCED -> mathColors.exoticViolet
                            }
                            val label = entry.permutation.toCycleNotation { tokenLabelLookup[it] ?: it.toString() }
                            FilterChip(
                                selected = entry.index == state.selectedTokenAutIndex,
                                onClick = { onSelectTokenAut(entry.index) },
                                label = { Text(label, style = MathMonoStyle) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipColor,
                                    selectedLabelColor = colorScheme.onPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = entry.index == state.selectedTokenAutIndex,
                                    borderColor = chipColor.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TokenGraphCanvasCard(
    tokenGraph: com.example.model.MathGraph,
    selectedTokenId: Int?,
    neighborIds: Set<Int>,
    activeEntry: com.example.model.TokenAutomorphismEntry?,
    animationTrigger: Int,
    accentColor: androidx.compose.ui.graphics.Color,
    onSelectTokenVertex: (Int) -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, colorScheme.outline),
        shape = RoundedCornerShape(0.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${tokenGraph.symbol}  (|V|=${tokenGraph.order}, |E|=${tokenGraph.size})",
                        style = MathMonoStyle,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    Text(
                        text = "Tap any configuration node to place tokens on G",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onReplay,
                    enabled = activeEntry != null && !activeEntry.permutation.isIdentity,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.testTag("token_animate_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Animate token automorphism", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Animate", style = MaterialTheme.typography.labelMedium)
                }
            }

            InteractiveGraphCanvas(
                graph = tokenGraph,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .testTag("token_graph_canvas"),
                activePermutation = activeEntry?.permutation,
                animationTrigger = animationTrigger,
                permutationAccentColor = accentColor,
                showPermutationArrows = true,
                selectedVertexId = selectedTokenId,
                highlightedVertexIds = neighborIds,
                allowDrag = false,
                onVertexTap = onSelectTokenVertex
            )
        }
    }
}

@Composable
private fun BaseTokenCanvasCard(
    baseGraph: com.example.model.MathGraph,
    activeTokens: Set<Int>,
    validSlideEdges: Set<GraphEdge>,
    baseLabelLookup: Map<Int, String>,
    sourceBaseAut: com.example.model.Permutation?,
    animationTrigger: Int,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val subsetStr = activeTokens.sorted().mapNotNull { baseLabelLookup[it] }.joinToString(", ")

    Card(
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, colorScheme.outline),
        shape = RoundedCornerShape(0.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Base ${baseGraph.symbol} • Tokens A = {$subsetStr}",
                        style = MathMonoStyle,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.secondary
                    )
                    Text(
                        text = "deg(A) = |E(A, V\\A)| = ${validSlideEdges.size} valid token slides",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            InteractiveGraphCanvas(
                graph = baseGraph,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .testTag("token_base_canvas"),
                activePermutation = sourceBaseAut,
                animationTrigger = animationTrigger,
                permutationAccentColor = accentColor,
                showPermutationArrows = sourceBaseAut != null && !sourceBaseAut.isIdentity,
                tokenVertexIds = activeTokens,
                highlightedEdges = validSlideEdges,
                allowDrag = false
            )
        }
    }
}

@Composable
private fun TokenStatTile(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    highlightColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
        shape = RoundedCornerShape(0.dp),
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MathMonoStyle.fontFamily),
                color = highlightColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
