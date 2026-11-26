package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PresetGraphs
import com.example.ui.components.InteractiveGraphCanvas
import com.example.ui.theme.LocalMathColors
import com.example.ui.theme.MathMonoStyle
import com.example.viewmodel.AutomorphUiState
import com.example.viewmodel.VisualizerMode

@Composable
fun VisualizerScreen(
    state: AutomorphUiState,
    onSelectPreset: (String) -> Unit,
    onSetMode: (VisualizerMode) -> Unit,
    onSelectAutomorphism: (Int) -> Unit,
    onReplayAnimation: () -> Unit,
    onSelectStabilizerVertex: (Int) -> Unit,
    onEditTapEmpty: (Float, Float) -> Unit,
    onEditTapVertex: (Int) -> Unit,
    onDeleteSelectedVertex: () -> Unit,
    onClearGraph: () -> Unit,
    onDragVertex: (Int, Float, Float) -> Unit,
    onSendToTokenLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val mathColors = LocalMathColors.current
    val graph = state.currentGraph
    val group = state.groupInfo
    val invariants = state.invariants

    val labelLookup = remember(graph) { graph.vertices.associate { it.id to it.label } }
    val activePerm = group.automorphisms.getOrNull(state.selectedAutomorphismIndex)
        ?: group.automorphisms.firstOrNull()

    val orbitMap = remember(group, state.visualizerMode) {
        if (state.visualizerMode == VisualizerMode.ORBITS) {
            buildMap<Int, Int> {
                group.orbits.forEachIndexed { idx, orbit ->
                    for (v in orbit) put(v, idx)
                }
            }
        } else null
    }

    val stabilizerPerms = remember(group, state.stabilizerVertexId, state.visualizerMode) {
        val vId = state.stabilizerVertexId
        if (state.visualizerMode == VisualizerMode.STABILIZER && vId != null) {
            group.stabilizerOf(vId)
        } else emptyList()
    }

    val stabilizerOrbit = remember(group, state.stabilizerVertexId, state.visualizerMode) {
        val vId = state.stabilizerVertexId
        if (state.visualizerMode == VisualizerMode.STABILIZER && vId != null) {
            group.orbitOf(vId)
        } else emptySet()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Canonical Graph Preset Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.testTag("preset_selector_row")
        ) {
            items(PresetGraphs.all, key = { it.id }) { preset ->
                val selected = graph.id == preset.id
                FilterChip(
                    selected = selected,
                    onClick = { onSelectPreset(preset.id) },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = preset.symbol,
                                style = MathMonoStyle,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colorScheme.primary,
                        selectedLabelColor = colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("preset_chip_${preset.id}")
                )
            }
        }

        // 2. Interactive Mode Selector
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("visualizer_mode_selector")
        ) {
            VisualizerMode.entries.forEachIndexed { idx, mode ->
                SegmentedButton(
                    selected = state.visualizerMode == mode,
                    onClick = { onSetMode(mode) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = idx,
                        count = VisualizerMode.entries.size
                    ),
                    label = {
                        Text(
                            text = mode.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }
        }

        // 3. Hero Interactive Drafting Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        ) {
            InteractiveGraphCanvas(
                graph = graph,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("main_graph_canvas"),
                activePermutation = when (state.visualizerMode) {
                    VisualizerMode.AUTOMORPHISM, VisualizerMode.STABILIZER -> activePerm
                    else -> null
                },
                animationTrigger = state.animationTrigger,
                permutationAccentColor = colorScheme.secondary,
                showPermutationArrows = state.visualizerMode == VisualizerMode.AUTOMORPHISM ||
                    state.visualizerMode == VisualizerMode.STABILIZER,
                orbitIndexByVertex = orbitMap,
                highlightedVertexIds = if (state.visualizerMode == VisualizerMode.STABILIZER) stabilizerOrbit else emptySet(),
                selectedVertexId = when (state.visualizerMode) {
                    VisualizerMode.STABILIZER -> state.stabilizerVertexId
                    VisualizerMode.EDIT -> state.editSelectedVertexId
                    else -> null
                },
                allowDrag = true,
                allowEmptyTap = state.visualizerMode == VisualizerMode.EDIT,
                onVertexTap = { vId ->
                    when (state.visualizerMode) {
                        VisualizerMode.STABILIZER -> onSelectStabilizerVertex(vId)
                        VisualizerMode.EDIT -> onEditTapVertex(vId)
                        else -> Unit
                    }
                },
                onEmptyTap = { nx, ny ->
                    if (state.visualizerMode == VisualizerMode.EDIT) {
                        onEditTapEmpty(nx, ny)
                    }
                },
                onVertexDrag = onDragVertex
            )

            // Floating Top-Left Group Identity Pill
            Surface(
                color = colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                shape = RoundedCornerShape(0.dp),
                border = BorderStroke(1.dp, colorScheme.outline),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Aut(${graph.symbol}) ≅ ${group.groupName}",
                        style = MathMonoStyle,
                        color = colorScheme.primary
                    )
                    Surface(
                        color = colorScheme.primaryContainer,
                        shape = RoundedCornerShape(0.dp)
                    ) {
                        Text(
                            text = if (group.truncated) "≥${group.groupOrder}" else "|Aut|=${group.groupOrder}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Floating Bottom-Right Quick Actions
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.visualizerMode == VisualizerMode.AUTOMORPHISM ||
                    state.visualizerMode == VisualizerMode.STABILIZER
                ) {
                    Button(
                        onClick = onReplayAnimation,
                        enabled = activePerm != null && !activePerm.isIdentity,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.secondary,
                            contentColor = colorScheme.onSecondary
                        ),
                        modifier = Modifier.testTag("animate_automorphism_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Animate automorphism",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Animate", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Floating Bottom-Left "Token Fₖ(G)" shortcut pill
            if (graph.order in 2..9) {
                Surface(
                    onClick = onSendToTokenLab,
                    color = colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(0.dp),
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .testTag("send_to_token_lab_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Hub,
                            contentDescription = "Explore token graph",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Build Fₖ(${graph.symbol})",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 4. Mode-Specific Control Panel
        when (state.visualizerMode) {
            VisualizerMode.AUTOMORPHISM -> {
                SymmetryControlCard(
                    graph = graph,
                    group = group,
                    selectedIndex = state.selectedAutomorphismIndex,
                    labelLookup = labelLookup,
                    onSelectIndex = onSelectAutomorphism
                )
            }
            VisualizerMode.ORBITS -> {
                OrbitBreakdownCard(
                    group = group,
                    labelLookup = labelLookup,
                    orbitPalette = mathColors.orbitPalette
                )
            }
            VisualizerMode.STABILIZER -> {
                StabilizerBreakdownCard(
                    selectedVertexId = state.stabilizerVertexId,
                    labelLookup = labelLookup,
                    group = group,
                    stabilizerPerms = stabilizerPerms,
                    orbit = stabilizerOrbit,
                    onSelectPerm = { perm ->
                        val idx = group.automorphisms.indexOf(perm)
                        if (idx >= 0) onSelectAutomorphism(idx)
                    }
                )
            }
            VisualizerMode.EDIT -> {
                EditModePanel(
                    vertexCount = graph.order,
                    selectedVertexLabel = state.editSelectedVertexId?.let { labelLookup[it] },
                    onDeleteSelected = onDeleteSelectedVertex,
                    onClear = onClearGraph
                )
            }
        }

        // 5. Graph Description & Structural Invariants Card
        InvariantsDiagnosticsCard(
            graph = graph,
            invariants = invariants,
            labelLookup = labelLookup
        )

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SymmetryControlCard(
    graph: com.example.model.MathGraph,
    group: com.example.model.AutomorphismGroupInfo,
    selectedIndex: Int,
    labelLookup: Map<Int, String>,
    onSelectIndex: (Int) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val active = group.automorphisms.getOrNull(selectedIndex) ?: return
    val cycleText = active.toCycleNotation { labelLookup[it] ?: it.toString() }
    val fixedLabels = active.fixedPoints().sorted().mapNotNull { labelLookup[it] }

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
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Active Automorphism φ",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = cycleText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = MathMonoStyle.fontFamily
                        ),
                        color = colorScheme.secondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricBadge("ord = ${active.order()}", colorScheme.primaryContainer, colorScheme.onPrimaryContainer)
                    MetricBadge(
                        text = if (fixedLabels.isEmpty()) "Fix = ∅" else "Fix = {${fixedLabels.joinToString(",")}}",
                        bg = colorScheme.tertiaryContainer,
                        fg = colorScheme.onTertiaryContainer
                    )
                }
            }

            Text(
                text = "All elements of Aut(${graph.symbol}) (${group.groupOrder}${if (group.truncated) "+" else ""}) — tap any to animate:",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("automorphism_selector_row")
            ) {
                itemsIndexed(group.automorphisms) { idx, perm ->
                    val label = perm.toCycleNotation { labelLookup[it] ?: it.toString() }
                    val isSelected = idx == selectedIndex
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectIndex(idx) },
                        label = {
                            Text(
                                text = label,
                                style = MathMonoStyle
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colorScheme.secondary,
                            selectedLabelColor = colorScheme.onSecondary
                        ),
                        modifier = Modifier.testTag("aut_chip_$idx")
                    )
                }
            }
        }
    }
}

@Composable
private fun OrbitBreakdownCard(
    group: com.example.model.AutomorphismGroupInfo,
    labelLookup: Map<Int, String>,
    orbitPalette: List<Color>
) {
    val colorScheme = MaterialTheme.colorScheme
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
                    text = "Orbit Partition (${group.orbits.size} ${if (group.orbits.size == 1) "orbit" else "orbits"})",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (group.isVertexTransitive) {
                        MetricBadge("Vertex-Transitive", colorScheme.tertiaryContainer, colorScheme.onTertiaryContainer)
                    }
                    if (group.isEdgeTransitive) {
                        MetricBadge("Edge-Transitive", colorScheme.primaryContainer, colorScheme.onPrimaryContainer)
                    }
                }
            }

            Text(
                text = "Vertices sharing a color are structurally equivalent: some φ ∈ Aut(G) maps any one onto another.",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                group.orbits.forEachIndexed { idx, orbit ->
                    val swatch = orbitPalette[idx % orbitPalette.size]
                    val members = orbit.sorted().mapNotNull { labelLookup[it] }.joinToString(", ")
                    Surface(
                        color = swatch.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(0.dp),
                        border = BorderStroke(1.dp, swatch.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                            )
                            Text(
                                text = "Orb${idx + 1} = {$members}",
                                style = MathMonoStyle,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StabilizerBreakdownCard(
    selectedVertexId: Int?,
    labelLookup: Map<Int, String>,
    group: com.example.model.AutomorphismGroupInfo,
    stabilizerPerms: List<com.example.model.Permutation>,
    orbit: Set<Int>,
    onSelectPerm: (com.example.model.Permutation) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val vLabel = selectedVertexId?.let { labelLookup[it] } ?: "—"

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
            Text(
                text = "Orbit–Stabilizer Theorem (Tap any vertex on canvas)",
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.primary
            )

            Surface(
                color = colorScheme.primaryContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "|Aut(G)| = |Orb($vLabel)| × |Stab($vLabel)|",
                        style = MathMonoStyle,
                        color = colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${group.groupOrder} = ${orbit.size} × ${stabilizerPerms.size}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MathMonoStyle.fontFamily),
                        color = colorScheme.primary
                    )
                }
            }

            Text(
                text = "Stab($vLabel) — automorphisms fixing vertex $vLabel (tap to animate):",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(stabilizerPerms) { perm ->
                    val label = perm.toCycleNotation { labelLookup[it] ?: it.toString() }
                    FilterChip(
                        selected = false,
                        onClick = { onSelectPerm(perm) },
                        label = { Text(label, style = MathMonoStyle) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditModePanel(
    vertexCount: Int,
    selectedVertexLabel: String?,
    onDeleteSelected: () -> Unit,
    onClear: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Interactive Graph Sandbox ($vertexCount / 12 vertices)",
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.primary
            )
            Text(
                text = if (selectedVertexLabel != null) {
                    "Vertex $selectedVertexLabel selected — tap another vertex to add/remove an edge, or delete it."
                } else {
                    "Tap empty space to add a vertex • Tap two vertices to toggle an edge • Drag vertices to arrange."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onDeleteSelected,
                    enabled = selectedVertexLabel != null,
                    modifier = Modifier.testTag("delete_vertex_button")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete selected vertex", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete Vertex")
                }
                OutlinedButton(
                    onClick = onClear,
                    enabled = vertexCount > 0,
                    modifier = Modifier.testTag("clear_graph_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear canvas", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Clear")
                }
            }
        }
    }
}

@Composable
private fun InvariantsDiagnosticsCard(
    graph: com.example.model.MathGraph,
    invariants: com.example.model.GraphInvariants,
    labelLookup: Map<Int, String>
) {
    val colorScheme = MaterialTheme.colorScheme
    val mathColors = LocalMathColors.current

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
            Text(
                text = "${graph.name} (${graph.symbol})",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = graph.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )

            // Key Graph Invariants Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InvariantPill("|V|", "${invariants.order}")
                InvariantPill("|E|", "${invariants.size}")
                InvariantPill("δ / Δ", "${invariants.minDegree} / ${invariants.maxDegree}")
                InvariantPill("diam", invariants.diameter?.toString() ?: "∞")
                InvariantPill("girth", invariants.girth?.toString() ?: "∞")
                InvariantPill("Bipartite", if (invariants.isBipartite) "Yes" else "No")
            }

            if (invariants.degreeSequence.isNotEmpty()) {
                Text(
                    text = "Degree sequence: (${invariants.degreeSequence.joinToString(", ")})",
                    style = MathMonoStyle,
                    color = colorScheme.onSurfaceVariant
                )
            }

            // Fabila-Monroy & Trujillo-Negrete Structural Obstruction Check
            val obstructions = mutableListOf<String>()
            if (invariants.hasInducedC4) obstructions.add("Induced C₄")
            if (invariants.hasInducedDiamond) obstructions.add("Induced Diamond (K₄−e)")
            if (invariants.separatingTwinPairs.isNotEmpty()) {
                val pairStr = invariants.separatingTwinPairs.joinToString(" ") { (u, v) ->
                    "{${labelLookup[u]},${labelLookup[v]}}"
                }
                obstructions.add("Separating Twins $pairStr")
            }

            Surface(
                color = if (obstructions.isEmpty() && invariants.isConnected) {
                    colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                } else {
                    mathColors.exoticVioletContainer.copy(alpha = 0.65f)
                },
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (obstructions.isEmpty() && invariants.isConnected) {
                            Icons.Outlined.CheckCircle
                        } else {
                            Icons.Outlined.WarningAmber
                        },
                        contentDescription = "Token automorphism theorem diagnostic",
                        tint = if (obstructions.isEmpty() && invariants.isConnected) {
                            colorScheme.tertiary
                        } else {
                            mathColors.exoticViolet
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (obstructions.isEmpty() && invariants.isConnected) {
                                "C₄- & Diamond-Free (Fabila-Monroy & Trujillo-Negrete)"
                            } else if (!invariants.isConnected) {
                                "Disconnected Graph (${invariants.componentCount} components)"
                            } else {
                                "Token-Graph Obstructions Present"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = if (obstructions.isEmpty() && invariants.isConnected) {
                                "Guaranteed minimal Aut(Fₖ(G)): every token-graph symmetry comes from Aut(G) (and complement c when n = 2k)."
                            } else {
                                "Detected: ${obstructions.joinToString(" • ")}. Non-induced automorphisms may appear in Fₖ(G)!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvariantPill(label: String, value: String) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = colorScheme.surfaceContainer,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MathMonoStyle,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
        }
    }
}

@Composable
fun MetricBadge(text: String, bg: Color, fg: Color) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(0.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
