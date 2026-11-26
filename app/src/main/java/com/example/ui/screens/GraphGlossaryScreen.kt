package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GlossaryCategory
import com.example.data.GlossaryEntry
import com.example.data.GlossaryRepository
import com.example.engine.TokenGraphEngine
import com.example.model.PresetGraphs
import com.example.ui.components.CrimsonFadingUnderline
import com.example.ui.components.GrimoireCategorySigil
import com.example.ui.components.GrimoireGaugeBar
import com.example.ui.components.GrimoireMenuChoice
import com.example.ui.components.GrimoireWindow
import com.example.ui.components.MiniGraphDiagram
import com.example.ui.components.chromaticGrimoireBorder
import com.example.ui.theme.AppPalette
import com.example.ui.theme.LocalMathColors
import com.example.ui.theme.MathMonoStyle
import com.example.viewmodel.AutomorphUiState

/**
 * Searchable Graph Theory Glossary styled in the dark gothic CRT RPG grimoire aesthetic:
 * pitch-black void, hairline chromatic-fringed frames, EB Garamond serif prose,
 * glowing esoteric sigil icons, and fading blood-crimson active underlines.
 */
@Composable
fun GraphGlossaryScreen(
    state: AutomorphUiState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (GlossaryCategory?) -> Unit,
    onTogglePinnedFilter: () -> Unit,
    onTogglePinEntry: (String) -> Unit,
    onOpenEntry: (String) -> Unit,
    onPopEntry: () -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onOpenInVisualizer: (String) -> Unit,
    onOpenInTokenLab: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeEntryId = state.glossaryHistory.lastOrNull()
    val activeEntry = activeEntryId?.let { GlossaryRepository.getById(it) }

    if (activeEntry != null) {
        BackHandler { onPopEntry() }
        val previousTitle = state.glossaryHistory.dropLast(1).lastOrNull()
            ?.let { GlossaryRepository.getById(it)?.title }
        GrimoireTermDetailView(
            entry = activeEntry,
            previousTitle = previousTitle,
            isPinned = activeEntry.id in state.pinnedGlossaryIds,
            onBack = onPopEntry,
            onTogglePin = { onTogglePinEntry(activeEntry.id) },
            onOpenRelated = onOpenEntry,
            onOpenInVisualizer = onOpenInVisualizer,
            onOpenInTokenLab = onOpenInTokenLab,
            modifier = modifier
        )
        return
    }

    val spec = LocalMathColors.current.spec
    val filteredEntries = remember(
        state.glossaryQuery,
        state.glossaryCategory,
        state.showPinnedOnly,
        state.pinnedGlossaryIds
    ) {
        GlossaryRepository.search(state.glossaryQuery, state.glossaryCategory).let { list ->
            if (state.showPinnedOnly) list.filter { it.id in state.pinnedGlossaryIds } else list
        }
    }

    val featuredEntries = remember {
        listOfNotNull(
            GlossaryRepository.getById("automorphism"),
            GlossaryRepository.getById("adjacency_matrix"),
            GlossaryRepository.getById("token_graph")
        )
    }

    val showFeaturedTrio = state.glossaryQuery.isBlank() &&
        state.glossaryCategory == null &&
        !state.showPinnedOnly

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Classic RPG Top Menu Strip (mirroring Items / Skills / Equip / Formation)
        GrimoireWindow(contentPadding = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("glossary_category_row"),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GrimoireMenuChoice(
                    text = "All",
                    selected = state.glossaryCategory == null && !state.showPinnedOnly,
                    onClick = {
                        onSelectCategory(null)
                        if (state.showPinnedOnly) onTogglePinnedFilter()
                    }
                )
                GlossaryCategory.entries.forEach { cat ->
                    GrimoireMenuChoice(
                        text = cat.label,
                        selected = state.glossaryCategory == cat,
                        onClick = {
                            onSelectCategory(if (state.glossaryCategory == cat) null else cat)
                        },
                        modifier = Modifier.testTag("glossary_cat_${cat.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = spec.divider)

            // Subtle search line + Pinned toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search glossary",
                    tint = spec.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (state.glossaryQuery.isEmpty()) {
                        Text(
                            text = "Search Automorphism, Adjacency Matrix, Token Graph…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = spec.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = state.glossaryQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = spec.ink),
                        cursorBrush = SolidColor(spec.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("glossary_search_input")
                    )
                }
                if (state.glossaryQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = spec.inkMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                GrimoireMenuChoice(
                    text = "Pinned",
                    trailing = "${state.pinnedGlossaryIds.size}",
                    selected = state.showPinnedOnly,
                    onClick = onTogglePinnedFilter,
                    modifier = Modifier.testTag("glossary_pinned_filter")
                )
            }
        }

        // 2. Main Scrollable Codex List (with Featured "Choose a Concept" Trio at the top!)
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("glossary_list"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 14.dp)
        ) {
            if (showFeaturedTrio && featuredEntries.size == 3) {
                item(key = "featured_trio") {
                    FeaturedConceptTrioWindow(
                        entries = featuredEntries,
                        onOpenEntry = onOpenEntry
                    )
                }
            }

            // Perched speaker-plate header for the codex results
            item(key = "codex_plate") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .background(spec.sheetBg)
                            .chromaticGrimoireBorder(spec)
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = state.glossaryCategory?.label ?: if (state.showPinnedOnly) "Pinned Entries" else "Graph Theory Codex",
                            style = MaterialTheme.typography.titleMedium,
                            color = spec.ink
                        )
                    }
                    Text(
                        text = "${filteredEntries.size} terms",
                        style = MaterialTheme.typography.bodySmall,
                        color = spec.inkMuted,
                        modifier = Modifier.padding(end = 4.dp, bottom = 4.dp)
                    )
                }
            }

            if (filteredEntries.isEmpty()) {
                item(key = "empty_codex") {
                    GrimoireWindow {
                        Text(
                            text = "Nothing in the codex matches \"${state.glossaryQuery}\".",
                            style = MaterialTheme.typography.bodyLarge,
                            color = spec.ink
                        )
                        Text(
                            text = "Try searching for Automorphism, Adjacency Matrix, Token Graph, Orbit, or Diamond.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = spec.inkMuted
                        )
                    }
                }
            } else {
                items(filteredEntries, key = { it.id }) { entry ->
                    GrimoireCodexEntryCard(
                        entry = entry,
                        isPinned = entry.id in state.pinnedGlossaryIds,
                        onClick = { onOpenEntry(entry.id) },
                        onTogglePin = { onTogglePinEntry(entry.id) }
                    )
                }
            }
        }
    }
}

/**
 * 3-column sigil showcase modeled directly on Screenshot 1 ("Choose a Skill: Greed / Nourishment / Aegis").
 */
@Composable
private fun FeaturedConceptTrioWindow(
    entries: List<GlossaryEntry>,
    onOpenEntry: (String) -> Unit
) {
    val spec = LocalMathColors.current.spec
    GrimoireWindow(contentPadding = 14.dp) {
        Text(
            text = "Choose a Concept",
            style = MaterialTheme.typography.titleLarge,
            color = spec.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            entries.forEachIndexed { idx, entry ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenEntry(entry.id) }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                        .testTag("featured_concept_${entry.id}")
                ) {
                    GrimoireCategorySigil(
                        category = entry.category,
                        size = 38.dp
                    )
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = spec.titleGold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = entry.symbol,
                        style = MathMonoStyle,
                        color = spec.inkMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = entry.shortSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = spec.ink.copy(alpha = 0.90f),
                        textAlign = TextAlign.Start,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (idx == 0) {
                        Spacer(Modifier.height(2.dp))
                        CrimsonFadingUnderline()
                    }
                }
            }
        }
    }
}

/**
 * Dialogue-box style glossary entry card (crimson portrait sigil left, gold title + serif definition right).
 */
@Composable
private fun GrimoireCodexEntryCard(
    entry: GlossaryEntry,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val spec = LocalMathColors.current.spec
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(spec.sheetBg.copy(alpha = 0.94f))
            .chromaticGrimoireBorder(spec)
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("glossary_card_${entry.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            GrimoireCategorySigil(
                category = entry.category,
                size = 46.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = spec.titleGold
                        )
                        Text(
                            text = "${entry.symbol}  ·  ${entry.category.label}",
                            style = MathMonoStyle,
                            color = spec.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isPinned) "Unpin term" else "Pin term",
                            tint = if (isPinned) spec.accent else spec.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = entry.formalDefinition,
                    style = MaterialTheme.typography.bodyMedium,
                    color = spec.ink,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Full Term Grimoire Detail Sheet styled directly after Screenshots 2, 3, and 4:
 * perched speaker plate, crimson-framed diagram portrait + formal definition dialogue box,
 * intuition & properties prose, thin crimson/violet bars, and right-aligned dialogue choice box.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrimoireTermDetailView(
    entry: GlossaryEntry,
    previousTitle: String?,
    isPinned: Boolean,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenRelated: (String) -> Unit,
    onOpenInVisualizer: (String) -> Unit,
    onOpenInTokenLab: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalMathColors.current.spec
    val previewPresetId = entry.visualizerPresetId ?: entry.tokenLabPresetId
    val previewGraph = remember(previewPresetId) { previewPresetId?.let { PresetGraphs.byId(it) } }
    val relatedEntries = remember(entry.relatedIds) {
        entry.relatedIds.mapNotNull { GlossaryRepository.getById(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Dialogue-Style Main Frame with Perched Speaker Plate [ Automorphism ]
        GrimoireWindow(
            titlePlate = entry.title,
            titlePlateTrailing = {
                GrimoireMenuChoice(
                    text = previousTitle?.let { "← $it" } ?: "← Codex",
                    selected = false,
                    onClick = onBack,
                    modifier = Modifier.testTag("glossary_back_button")
                )
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Crimson-framed portrait box (MiniGraphDiagram or glowing category sigil)
                if (previewGraph != null) {
                    MiniGraphDiagram(
                        graph = previewGraph,
                        modifier = Modifier.size(86.dp)
                    )
                } else {
                    GrimoireCategorySigil(
                        category = entry.category,
                        size = 76.dp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${entry.symbol}  ·  ${entry.category.label}",
                        style = MathMonoStyle,
                        color = spec.titleGold
                    )
                    Text(
                        text = entry.formalDefinition,
                        style = MaterialTheme.typography.bodyLarge,
                        color = spec.ink
                    )
                }
            }
        }

        // 2. Right-aligned RPG Dialogue Choice Menu (mirroring "Who are you? / Where is my brother? / Attack")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            GrimoireWindow(
                contentPadding = 10.dp,
                modifier = Modifier.widthIn(min = 210.dp, max = 300.dp)
            ) {
                if (entry.visualizerPresetId != null) {
                    GrimoireMenuChoice(
                        text = "Explore in Visualizer",
                        selected = true,
                        onClick = { onOpenInVisualizer(entry.visualizerPresetId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("glossary_launch_visualizer")
                    )
                }
                if (entry.tokenLabPresetId != null) {
                    val k = entry.tokenLabK ?: 2
                    GrimoireMenuChoice(
                        text = "Inspect Token Graph F${TokenGraphEngine.subscriptDigit(k)}",
                        selected = entry.visualizerPresetId == null,
                        onClick = { onOpenInTokenLab(entry.tokenLabPresetId, k) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("glossary_launch_token_lab")
                    )
                }
                GrimoireMenuChoice(
                    text = if (isPinned) "Remove Pin" else "Pin to Grimoire",
                    selected = false,
                    onClick = onTogglePin,
                    modifier = Modifier.fillMaxWidth()
                )
                GrimoireMenuChoice(
                    text = "Return to Codex",
                    selected = false,
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 3. Intuition & Worked Example Frame
        GrimoireWindow(titlePlate = "Insight & Example") {
            Text(
                text = entry.intuition,
                style = MaterialTheme.typography.bodyLarge,
                color = spec.ink
            )
            HorizontalDivider(thickness = 1.dp, color = spec.divider)
            Text(
                text = "Worked Example",
                style = MaterialTheme.typography.titleSmall,
                color = spec.titleGold
            )
            Text(
                text = entry.example,
                style = MaterialTheme.typography.bodyMedium,
                color = spec.ink.copy(alpha = 0.92f)
            )
        }

        // 4. Key Properties + Dual Blood-Crimson & Arcane-Violet Bars (mirroring Screenshot 6)
        if (entry.keyProperties.isNotEmpty()) {
            GrimoireWindow(titlePlate = "Properties & Theorems") {
                entry.keyProperties.forEachIndexed { idx, prop ->
                    if (idx > 0) {
                        HorizontalDivider(thickness = 1.dp, color = spec.divider)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${idx + 1}.",
                            style = MaterialTheme.typography.titleSmall,
                            color = spec.titleGold
                        )
                        Text(
                            text = prop,
                            style = MaterialTheme.typography.bodyMedium,
                            color = spec.ink,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GrimoireGaugeBar(
                        label = "Properties",
                        valueText = "${entry.keyProperties.size}",
                        fraction = (entry.keyProperties.size / 5f).coerceIn(0.2f, 1f),
                        fillColor = spec.accent,
                        modifier = Modifier.weight(1f)
                    )
                    GrimoireGaugeBar(
                        label = "Cross-Links",
                        valueText = "${relatedEntries.size}",
                        fraction = (relatedEntries.size / 5f).coerceIn(0.2f, 1f),
                        fillColor = spec.exotic,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Cross-Referenced Related Terms
        if (relatedEntries.isNotEmpty()) {
            GrimoireWindow(titlePlate = "Related Entries") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    relatedEntries.forEach { rel ->
                        GrimoireMenuChoice(
                            text = rel.title,
                            trailing = rel.symbol,
                            selected = false,
                            onClick = { onOpenRelated(rel.id) },
                            modifier = Modifier.testTag("related_term_${rel.id}")
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
