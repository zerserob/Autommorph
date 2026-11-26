package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Polyline
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.outlined.Polyline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CrimsonFadingUnderline
import com.example.ui.components.chromaticGrimoireBorder
import com.example.ui.components.crtAtmosphereBackground
import com.example.ui.screens.GraphGlossaryScreen
import com.example.ui.screens.GroupLabScreen
import com.example.ui.screens.TokenLabScreen
import com.example.ui.screens.VisualizerScreen
import com.example.ui.theme.AppPalette
import com.example.ui.theme.AutomorphTheme
import com.example.ui.theme.LocalMathColors
import com.example.ui.theme.MathMonoStyle
import com.example.viewmodel.AppTab
import com.example.viewmodel.AutomorphViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AutomorphViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            AutomorphTheme(palette = state.selectedPalette) {
                AutomorphAppShell(vm = vm)
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val destinations = listOf(
    NavDestination(
        tab = AppTab.GLOSSARY,
        label = "Glossary",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_glossary"
    ),
    NavDestination(
        tab = AppTab.VISUALIZER,
        label = "Visualizer",
        selectedIcon = Icons.Filled.Polyline,
        unselectedIcon = Icons.Outlined.Polyline,
        testTag = "nav_visualizer"
    ),
    NavDestination(
        tab = AppTab.TOKEN_LAB,
        label = "Token Lab",
        selectedIcon = Icons.Filled.Hub,
        unselectedIcon = Icons.Outlined.Hub,
        testTag = "nav_token_lab"
    ),
    NavDestination(
        tab = AppTab.GROUP_LAB,
        label = "Group Lab",
        selectedIcon = Icons.Filled.Functions,
        unselectedIcon = Icons.Outlined.Functions,
        testTag = "nav_group_lab"
    )
)

@Composable
fun AutomorphAppShell(vm: AutomorphViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val spec = LocalMathColors.current.spec
    var paletteMenuOpen by remember { mutableStateOf(false) }

    if (paletteMenuOpen) {
        BackHandler { paletteMenuOpen = false }
    } else if (state.activeTab != AppTab.GLOSSARY && state.glossaryHistory.isEmpty()) {
        BackHandler { vm.selectTab(AppTab.GLOSSARY) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .crtAtmosphereBackground(spec)
    ) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = Color.Transparent,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(spec.sheetBg.copy(alpha = 0.94f))
                            .chromaticGrimoireBorder(spec)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Automorph",
                                style = MaterialTheme.typography.headlineSmall,
                                color = spec.titleGold
                            )
                            Text(
                                text = "Aut(G) · Fₖ(G)",
                                style = MathMonoStyle,
                                color = spec.inkMuted
                            )
                        }

                        // Subtle Palette Switcher Trigger (opens in-window Grimoire overlay — no PopupWindow)
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clickable { paletteMenuOpen = !paletteMenuOpen }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("theme_toggle_button"),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(spec.accent)
                                        .border(1.dp, spec.border)
                                )
                                Text(
                                    text = state.selectedPalette.spec.shortLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = spec.ink
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            CrimsonFadingUnderline(modifier = Modifier.width(64.dp))
                        }
                    }
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    GrimoireBottomNavBar(
                        activeTab = state.activeTab,
                        onSelectTab = vm::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    GrimoireSideNavRail(
                        activeTab = state.activeTab,
                        onSelectTab = vm::selectTab
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1100.dp)

                    when (state.activeTab) {
                        AppTab.GLOSSARY -> GraphGlossaryScreen(
                            state = state,
                            onQueryChange = vm::updateGlossaryQuery,
                            onSelectCategory = vm::selectGlossaryCategory,
                            onTogglePinnedFilter = vm::toggleShowPinnedOnly,
                            onTogglePinEntry = vm::togglePinGlossaryEntry,
                            onOpenEntry = vm::openGlossaryEntry,
                            onPopEntry = vm::popGlossaryEntry,
                            onSelectPalette = vm::selectPalette,
                            onOpenInVisualizer = vm::openPresetInVisualizer,
                            onOpenInTokenLab = vm::openInTokenLab,
                            modifier = contentModifier
                        )

                        AppTab.VISUALIZER -> VisualizerScreen(
                            state = state,
                            onSelectPreset = vm::loadPreset,
                            onSetMode = vm::setVisualizerMode,
                            onSelectAutomorphism = { vm.selectAutomorphism(it, animate = true) },
                            onReplayAnimation = vm::triggerAnimation,
                            onSelectStabilizerVertex = vm::selectStabilizerVertex,
                            onEditTapEmpty = vm::onEditCanvasTapEmpty,
                            onEditTapVertex = vm::onEditVertexTap,
                            onDeleteSelectedVertex = vm::deleteSelectedEditVertex,
                            onClearGraph = vm::clearCustomGraph,
                            onDragVertex = vm::moveVertex,
                            onSendToTokenLab = vm::sendVisualizerGraphToTokenLab,
                            modifier = contentModifier
                        )

                        AppTab.TOKEN_LAB -> TokenLabScreen(
                            state = state,
                            onSelectBasePreset = vm::selectTokenBasePreset,
                            onSelectK = vm::selectTokenK,
                            onApplyDuality = vm::applyComplementDuality,
                            onSelectTokenVertex = vm::selectTokenVertex,
                            onSelectFilter = vm::selectTokenAutFilter,
                            onSelectTokenAut = { vm.selectTokenAutomorphism(it, animate = true) },
                            onReplayAnimation = vm::triggerTokenAnimation,
                            modifier = contentModifier
                        )

                        AppTab.GROUP_LAB -> GroupLabScreen(
                            state = state,
                            onSelectPreset = vm::loadPreset,
                            onSelectLeft = vm::selectComposeLeft,
                            onSelectRight = vm::selectComposeRight,
                            onSelectCayleyPair = vm::selectCayleyPair,
                            onReplayComposition = vm::triggerGroupAnimation,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }

        // In-window Grimoire palette selector overlay (avoids native PopupWindow / BLASTBufferQueue teardown race)
        AnimatedVisibility(
            visible = paletteMenuOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { paletteMenuOpen = false }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 66.dp, end = 14.dp)
                        .width(236.dp)
                        .background(spec.sheetBg)
                        .chromaticGrimoireBorder(spec)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Grimoire Palette",
                        style = MaterialTheme.typography.titleSmall,
                        color = spec.titleGold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    AppPalette.entries.forEach { palette ->
                        val pSpec = palette.spec
                        val isSelected = palette == state.selectedPalette
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    paletteMenuOpen = false
                                    vm.selectPalette(palette)
                                }
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                .testTag("palette_option_${pSpec.id}"),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = pSpec.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isSelected) spec.titleGold else spec.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    listOf(pSpec.paperBg, pSpec.titleGold, pSpec.accent).forEach { swatch ->
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(swatch)
                                                .border(1.dp, spec.border)
                                        )
                                    }
                                }
                            }
                            if (isSelected) {
                                Spacer(Modifier.height(4.dp))
                                CrimsonFadingUnderline()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrimoireBottomNavBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val spec = LocalMathColors.current.spec
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(spec.paperBg)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(spec.sheetBg.copy(alpha = 0.95f))
                .chromaticGrimoireBorder(spec)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { dest ->
                val selected = activeTab == dest.tab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clickable { onSelectTab(dest.tab) }
                        .padding(horizontal = 4.dp, vertical = 5.dp)
                        .testTag(dest.testTag)
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = if (selected) spec.titleGold else spec.inkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) spec.titleGold else spec.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    if (selected) {
                        CrimsonFadingUnderline(modifier = Modifier.fillMaxWidth(0.75f))
                    } else {
                        Spacer(Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun GrimoireSideNavRail(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val spec = LocalMathColors.current.spec
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .navigationBarsPadding()
            .padding(start = 14.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .width(104.dp)
                .fillMaxHeight()
                .background(spec.sheetBg.copy(alpha = 0.95f))
                .chromaticGrimoireBorder(spec)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            destinations.forEach { dest ->
                val selected = activeTab == dest.tab
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { onSelectTab(dest.tab) }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .testTag(dest.testTag),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                            tint = if (selected) spec.titleGold else spec.inkMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) spec.titleGold else spec.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    if (selected) {
                        CrimsonFadingUnderline()
                    } else {
                        Spacer(Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}
