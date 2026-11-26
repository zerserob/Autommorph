package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.PresetGraphs
import com.example.ui.components.InteractiveGraphCanvas
import com.example.ui.theme.LocalMathColors
import com.example.ui.theme.MathMonoStyle
import com.example.viewmodel.AutomorphUiState

@Composable
fun GroupLabScreen(
    state: AutomorphUiState,
    onSelectPreset: (String) -> Unit,
    onSelectLeft: (Int) -> Unit,
    onSelectRight: (Int) -> Unit,
    onSelectCayleyPair: (Int, Int) -> Unit,
    onReplayComposition: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val mathColors = LocalMathColors.current
    val graph = state.currentGraph
    val group = state.groupInfo
    val perms = group.automorphisms
    val labelLookup = remember(graph) { graph.vertices.associate { it.id to it.label } }

    val left = perms.getOrNull(state.composeLeftIndex) ?: perms.first()
    val right = perms.getOrNull(state.composeRightIndex) ?: perms.first()
    val productLR = remember(left, right) { left compose right }
    val productRL = remember(left, right) { right compose left }
    val commutes = productLR == productRL

    val leftCycle = left.toCycleNotation { labelLookup[it] ?: it.toString() }
    val rightCycle = right.toCycleNotation { labelLookup[it] ?: it.toString() }
    val lrCycle = productLR.toCycleNotation { labelLookup[it] ?: it.toString() }
    val rlCycle = productRL.toCycleNotation { labelLookup[it] ?: it.toString() }
    val leftInvCycle = left.inverse().toCycleNotation { labelLookup[it] ?: it.toString() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header & Quick Graph Switcher
        Text(
            text = "Algebraic Group Lab",
            style = MaterialTheme.typography.headlineSmall
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PresetGraphs.all, key = { it.id }) { preset ->
                FilterChip(
                    selected = graph.id == preset.id,
                    onClick = { onSelectPreset(preset.id) },
                    label = { Text("${preset.symbol} ${preset.name}", style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colorScheme.primary,
                        selectedLabelColor = colorScheme.onPrimary
                    )
                )
            }
        }

        // 2. Algebraic Group Identity Banner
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
                    Column {
                        Text(
                            text = "Aut(${graph.symbol})",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = group.groupName,
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MathMonoStyle.fontFamily),
                            color = colorScheme.primary
                        )
                    }
                    MetricBadge(
                        text = if (group.isAbelian) "Abelian" else "Non-Abelian",
                        bg = if (group.isAbelian) colorScheme.tertiaryContainer else colorScheme.secondaryContainer,
                        fg = if (group.isAbelian) colorScheme.onTertiaryContainer else colorScheme.onSecondaryContainer
                    )
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBadge(
                        text = "Order = ${group.groupOrder}${if (group.truncated) "+" else ""}",
                        bg = colorScheme.primaryContainer,
                        fg = colorScheme.onPrimaryContainer
                    )
                    MetricBadge(
                        text = "|Z(G)| = ${group.centerSize}",
                        bg = colorScheme.surfaceContainerHigh,
                        fg = colorScheme.onSurface
                    )
                    MetricBadge(
                        text = "Orbits = ${group.orbits.size}",
                        bg = colorScheme.surfaceContainerHigh,
                        fg = colorScheme.onSurface
                    )
                }
            }
        }

        // 3. Interactive Composition Playground (φ ∘ ψ)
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
                        text = "Composition Lab (φ ∘ ψ)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(
                        onClick = onReplayComposition,
                        enabled = !productLR.isIdentity,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorScheme.secondary),
                        modifier = Modifier.testTag("group_animate_composition_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Animate composition", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Animate φ∘ψ", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Text("Choose φ (left, applied second):", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(perms.take(24)) { idx, p ->
                        FilterChip(
                            selected = idx == state.composeLeftIndex,
                            onClick = { onSelectLeft(idx) },
                            label = { Text(p.toCycleNotation { labelLookup[it] ?: it.toString() }, style = MathMonoStyle) }
                        )
                    }
                }

                Text("Choose ψ (right, applied first):", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(perms.take(24)) { idx, p ->
                        FilterChip(
                            selected = idx == state.composeRightIndex,
                            onClick = { onSelectRight(idx) },
                            label = { Text(p.toCycleNotation { labelLookup[it] ?: it.toString() }, style = MathMonoStyle) }
                        )
                    }
                }

                // Algebraic product comparison readout
                Surface(
                    color = colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "φ ∘ ψ = $leftCycle ∘ $rightCycle = $lrCycle",
                            style = MathMonoStyle,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.secondary
                        )
                        Text(
                            text = "ψ ∘ φ = $rightCycle ∘ $leftCycle = $rlCycle",
                            style = MathMonoStyle,
                            color = colorScheme.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MetricBadge(
                                text = if (commutes) "Commute: φ∘ψ = ψ∘φ" else "Non-commuting!",
                                bg = if (commutes) colorScheme.tertiaryContainer else mathColors.exoticVioletContainer,
                                fg = if (commutes) colorScheme.onTertiaryContainer else mathColors.exoticViolet
                            )
                            MetricBadge(
                                text = "φ⁻¹ = $leftInvCycle",
                                bg = colorScheme.primaryContainer,
                                fg = colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Live visual preview of φ ∘ ψ on the graph
                InteractiveGraphCanvas(
                    graph = graph,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .testTag("group_composition_canvas"),
                    activePermutation = productLR,
                    animationTrigger = state.groupAnimationTrigger,
                    permutationAccentColor = colorScheme.secondary,
                    showPermutationArrows = true,
                    allowDrag = false
                )
            }
        }

        // 4. Interactive Cayley Multiplication Table
        val tableLimit = minOf(perms.size, 12)
        val permToIndex = remember(perms) { perms.withIndex().associate { it.value to it.index } }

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
                    text = if (perms.size <= 12) {
                        "Cayley Multiplication Table (${perms.size} × ${perms.size})"
                    } else {
                        "Principal Cayley Block (first $tableLimit of ${perms.size} elements)"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Tap any cell (gᵢ, gⱼ) to load gᵢ ∘ gⱼ into the Composition Lab. Symmetric across the diagonal iff Abelian.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )

                val palette = mathColors.orbitPalette
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("cayley_table")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        // Header row
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            CayleyCell(
                                text = "∘",
                                bg = colorScheme.surfaceContainerHigh,
                                fg = colorScheme.primary,
                                isHeader = true
                            )
                            for (j in 0 until tableLimit) {
                                CayleyCell(
                                    text = "g$j",
                                    bg = colorScheme.surfaceContainerHigh,
                                    fg = colorScheme.onSurface,
                                    isHeader = true
                                )
                            }
                        }

                        // Rows
                        for (i in 0 until tableLimit) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                CayleyCell(
                                    text = "g$i",
                                    bg = colorScheme.surfaceContainerHigh,
                                    fg = colorScheme.onSurface,
                                    isHeader = true
                                )
                                for (j in 0 until tableLimit) {
                                    val prod = perms[i] compose perms[j]
                                    val prodIdx = permToIndex[prod]
                                    val ord = prod.order()
                                    val cellTint = if (ord == 1) {
                                        colorScheme.tertiary.copy(alpha = 0.22f)
                                    } else {
                                        palette[(ord - 1) % palette.size].copy(alpha = 0.16f)
                                    }
                                    val isSelectedCell = i == state.composeLeftIndex && j == state.composeRightIndex
                                    CayleyCell(
                                        text = if (prodIdx != null) "g$prodIdx" else "?",
                                        bg = if (isSelectedCell) colorScheme.secondary else cellTint,
                                        fg = if (isSelectedCell) colorScheme.onSecondary else colorScheme.onSurface,
                                        isHeader = false,
                                        onClick = { onSelectCayleyPair(i, j) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Legend of g0..g_{n-1}
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (i in 0 until tableLimit) {
                        val c = perms[i].toCycleNotation { labelLookup[it] ?: it.toString() }
                        Text(
                            text = "g$i = $c  (ord ${perms[i].order()})",
                            style = MathMonoStyle,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 5. Element Order Distribution Bar Chart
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
                    text = "Element Order Distribution",
                    style = MaterialTheme.typography.titleMedium
                )
                val spec = mathColors.spec
                val maxCount = (group.orderDistribution.values.maxOrNull() ?: 1).coerceAtLeast(1)
                group.orderDistribution.forEach { (ord, count) ->
                    com.example.ui.components.GrimoireGaugeBar(
                        label = "Order $ord",
                        valueText = "$count",
                        fraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0.06f, 1f),
                        fillColor = when (ord) {
                            1 -> spec.secondary
                            2 -> spec.accent
                            else -> spec.exotic
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun CayleyCell(
    text: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    isHeader: Boolean,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(0.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 40.dp, height = 34.dp)
            .clip(shape)
            .background(bg)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
    }
}
