package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GlossaryCategory
import com.example.engine.AutomorphismEngine
import com.example.engine.TokenGraphEngine
import com.example.model.AutomorphismGroupInfo
import com.example.model.GraphEdge
import com.example.model.GraphInvariants
import com.example.model.GraphVertex
import com.example.model.MathGraph
import com.example.model.PresetGraphs
import com.example.model.TokenAutomorphismClass
import com.example.model.TokenGraphAnalysis
import com.example.ui.theme.AppPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab {
    VISUALIZER,
    TOKEN_LAB,
    GROUP_LAB,
    GLOSSARY
}

enum class VisualizerMode(val label: String) {
    AUTOMORPHISM("Symmetry"),
    ORBITS("Orbits"),
    STABILIZER("Stabilizer"),
    EDIT("Edit Graph")
}

enum class TokenAutFilter(val label: String) {
    ALL("All"),
    INDUCED("Induced ι"),
    COMPLEMENT("Complement c"),
    NON_INDUCED("Non-Induced")
}

data class AutomorphUiState(
    val activeTab: AppTab = AppTab.GLOSSARY,
    val selectedPalette: AppPalette = AppPalette.ATER_SANGUIS,

    // Visualizer & Group Lab
    val currentGraph: MathGraph = PresetGraphs.cycle4(),
    val groupInfo: AutomorphismGroupInfo = AutomorphismEngine.computeAutomorphismGroup(PresetGraphs.cycle4()),
    val invariants: GraphInvariants = AutomorphismEngine.computeInvariants(PresetGraphs.cycle4()),
    val visualizerMode: VisualizerMode = VisualizerMode.AUTOMORPHISM,
    val selectedAutomorphismIndex: Int = 1,
    val animationTrigger: Int = 0,
    val stabilizerVertexId: Int? = 0,
    val editSelectedVertexId: Int? = null,
    val isComputingGraph: Boolean = false,

    // Token Lab
    val tokenBaseGraph: MathGraph = PresetGraphs.cycle4(),
    val tokenK: Int = 2,
    val tokenAnalysis: TokenGraphAnalysis? = null,
    val selectedTokenVertexId: Int? = 0,
    val selectedTokenAutIndex: Int = 0,
    val tokenAutFilter: TokenAutFilter = TokenAutFilter.ALL,
    val tokenAnimationTrigger: Int = 0,
    val isComputingToken: Boolean = false,
    val tokenErrorMessage: String? = null,

    // Group Lab
    val composeLeftIndex: Int = 1,
    val composeRightIndex: Int = 2,
    val groupAnimationTrigger: Int = 0,

    // Glossary
    val glossaryQuery: String = "",
    val glossaryCategory: GlossaryCategory? = null,
    val showPinnedOnly: Boolean = false,
    val pinnedGlossaryIds: Set<String> = setOf("automorphism", "adjacency_matrix", "token_graph", "counterexample_c4"),
    val glossaryHistory: List<String> = emptyList()
)

class AutomorphViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AutomorphUiState())
    val uiState: StateFlow<AutomorphUiState> = _uiState.asStateFlow()

    private var graphComputeJob: Job? = null
    private var tokenComputeJob: Job? = null

    init {
        // Compute initial F_2(C_4) token lab analysis asynchronously
        recomputeTokenLab(PresetGraphs.cycle4(), k = 2, autoSelectNonInduced = true)
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectPalette(palette: AppPalette) {
        _uiState.update { it.copy(selectedPalette = palette) }
    }

    fun cyclePalette() {
        _uiState.update { state ->
            val all = AppPalette.entries
            val nextIdx = (all.indexOf(state.selectedPalette) + 1) % all.size
            state.copy(selectedPalette = all[nextIdx])
        }
    }

    // region Visualizer Actions

    fun loadPreset(presetId: String) {
        val preset = PresetGraphs.byId(presetId)
        updateGraphAndRecompute(preset, resetMode = false)
    }

    fun openPresetInVisualizer(presetId: String) {
        val preset = PresetGraphs.byId(presetId)
        _uiState.update {
            it.copy(
                activeTab = AppTab.VISUALIZER,
                visualizerMode = VisualizerMode.AUTOMORPHISM,
                editSelectedVertexId = null
            )
        }
        updateGraphAndRecompute(preset, resetMode = false)
    }

    fun setVisualizerMode(mode: VisualizerMode) {
        _uiState.update { state ->
            val defaultStab = state.stabilizerVertexId
                ?.takeIf { id -> state.currentGraph.vertices.any { it.id == id } }
                ?: state.currentGraph.vertices.firstOrNull()?.id
            state.copy(
                visualizerMode = mode,
                editSelectedVertexId = null,
                stabilizerVertexId = defaultStab
            )
        }
    }

    fun selectAutomorphism(index: Int, animate: Boolean = true) {
        _uiState.update { state ->
            val clamped = index.coerceIn(0, (state.groupInfo.automorphisms.size - 1).coerceAtLeast(0))
            state.copy(
                selectedAutomorphismIndex = clamped,
                animationTrigger = if (animate) state.animationTrigger + 1 else state.animationTrigger
            )
        }
    }

    fun triggerAnimation() {
        _uiState.update { it.copy(animationTrigger = it.animationTrigger + 1) }
    }

    fun selectStabilizerVertex(vertexId: Int) {
        _uiState.update { it.copy(stabilizerVertexId = vertexId) }
    }

    // Interactive Edit Mode operations
    fun onEditCanvasTapEmpty(nx: Float, ny: Float) {
        val graph = _uiState.value.currentGraph
        if (graph.order >= 12) return // Keep interactive computation fast and canvas clean
        val nextId = (graph.vertices.maxOfOrNull { it.id } ?: -1) + 1
        val nextLabel = (nextId + 1).toString()
        val newVertex = GraphVertex(
            id = nextId,
            label = nextLabel,
            x = nx.coerceIn(0.10f, 0.90f),
            y = ny.coerceIn(0.10f, 0.90f)
        )
        val updated = graph.copy(
            id = "custom",
            name = "Custom Graph",
            symbol = "G(${graph.order + 1}, ${graph.size})",
            description = "Interactive custom graph constructed in the canvas editor.",
            vertices = graph.vertices + newVertex
        )
        _uiState.update { it.copy(editSelectedVertexId = null) }
        updateGraphAndRecompute(updated, resetMode = false)
    }

    fun onEditVertexTap(vertexId: Int) {
        val state = _uiState.value
        val selected = state.editSelectedVertexId
        if (selected == null) {
            _uiState.update { it.copy(editSelectedVertexId = vertexId) }
        } else if (selected == vertexId) {
            _uiState.update { it.copy(editSelectedVertexId = null) }
        } else {
            val edge = GraphEdge.of(selected, vertexId)
            val newEdges = if (edge in state.currentGraph.edges) {
                state.currentGraph.edges - edge
            } else {
                state.currentGraph.edges + edge
            }
            val updated = state.currentGraph.copy(
                id = "custom",
                name = "Custom Graph",
                symbol = "G(${state.currentGraph.order}, ${newEdges.size})",
                description = "Interactive custom graph constructed in the canvas editor.",
                edges = newEdges
            )
            _uiState.update { it.copy(editSelectedVertexId = null) }
            updateGraphAndRecompute(updated, resetMode = false)
        }
    }

    fun deleteSelectedEditVertex() {
        val state = _uiState.value
        val targetId = state.editSelectedVertexId ?: return
        val newVerts = state.currentGraph.vertices.filterNot { it.id == targetId }
        val newEdges = state.currentGraph.edges.filterNot { it.u == targetId || it.v == targetId }.toSet()
        val updated = state.currentGraph.copy(
            id = "custom",
            name = "Custom Graph",
            symbol = "G(${newVerts.size}, ${newEdges.size})",
            description = "Interactive custom graph constructed in the canvas editor.",
            vertices = newVerts,
            edges = newEdges
        )
        _uiState.update { it.copy(editSelectedVertexId = null) }
        updateGraphAndRecompute(updated, resetMode = false)
    }

    fun clearCustomGraph() {
        val empty = MathGraph(
            id = "custom",
            name = "Custom Graph",
            symbol = "G(0, 0)",
            description = "Tap anywhere on the drafting canvas to place vertices.",
            vertices = emptyList(),
            edges = emptySet()
        )
        _uiState.update { it.copy(editSelectedVertexId = null) }
        updateGraphAndRecompute(empty, resetMode = false)
    }

    fun moveVertex(vertexId: Int, nx: Float, ny: Float) {
        _uiState.update { state ->
            val updatedVerts = state.currentGraph.vertices.map { v ->
                if (v.id == vertexId) v.copy(x = nx.coerceIn(0.08f, 0.92f), y = ny.coerceIn(0.08f, 0.92f))
                else v
            }
            state.copy(currentGraph = state.currentGraph.copy(vertices = updatedVerts))
        }
    }

    private fun updateGraphAndRecompute(graph: MathGraph, resetMode: Boolean) {
        graphComputeJob?.cancel()
        _uiState.update {
            it.copy(
                currentGraph = graph,
                isComputingGraph = true,
                visualizerMode = if (resetMode) VisualizerMode.AUTOMORPHISM else it.visualizerMode
            )
        }
        graphComputeJob = viewModelScope.launch {
            val (groupInfo, invariants) = withContext(Dispatchers.Default) {
                AutomorphismEngine.computeAutomorphismGroup(graph) to
                    AutomorphismEngine.computeInvariants(graph)
            }
            _uiState.update { state ->
                val maxIdx = (groupInfo.automorphisms.size - 1).coerceAtLeast(0)
                val defaultAut = if (groupInfo.automorphisms.size > 1) 1 else 0
                val defaultRight = if (groupInfo.automorphisms.size > 2) 2 else defaultAut
                val stabId = state.stabilizerVertexId
                    ?.takeIf { id -> graph.vertices.any { it.id == id } }
                    ?: graph.vertices.firstOrNull()?.id
                state.copy(
                    groupInfo = groupInfo,
                    invariants = invariants,
                    selectedAutomorphismIndex = defaultAut.coerceAtMost(maxIdx),
                    composeLeftIndex = defaultAut.coerceAtMost(maxIdx),
                    composeRightIndex = defaultRight.coerceAtMost(maxIdx),
                    stabilizerVertexId = stabId,
                    isComputingGraph = false
                )
            }
        }
    }

    // endregion

    // region Token Lab Actions

    fun openInTokenLab(presetId: String, k: Int = 2) {
        val preset = PresetGraphs.byId(presetId)
        _uiState.update { it.copy(activeTab = AppTab.TOKEN_LAB) }
        recomputeTokenLab(preset, k, autoSelectNonInduced = true)
    }

    fun sendVisualizerGraphToTokenLab() {
        val current = _uiState.value.currentGraph
        val safeK = if (current.order >= 4) 2 else 1
        _uiState.update { it.copy(activeTab = AppTab.TOKEN_LAB) }
        recomputeTokenLab(current, safeK, autoSelectNonInduced = true)
    }

    fun selectTokenBasePreset(presetId: String) {
        val preset = PresetGraphs.byId(presetId)
        val validK = _uiState.value.tokenK.coerceIn(1, (preset.order - 1).coerceAtLeast(1))
        val targetK = if (TokenGraphEngine.binomial(preset.order, validK) > TokenGraphEngine.MAX_TOKEN_VERTICES) {
            2.coerceAtMost((preset.order - 1).coerceAtLeast(1))
        } else {
            validK
        }
        recomputeTokenLab(preset, targetK, autoSelectNonInduced = true)
    }

    fun selectTokenK(k: Int) {
        val base = _uiState.value.tokenBaseGraph
        if (k < 1 || k >= base.order) return
        recomputeTokenLab(base, k, autoSelectNonInduced = true)
    }

    fun applyComplementDuality() {
        val base = _uiState.value.tokenBaseGraph
        val dualK = base.order - _uiState.value.tokenK
        if (dualK in 1 until base.order) {
            recomputeTokenLab(base, dualK, autoSelectNonInduced = false)
        }
    }

    fun selectTokenVertex(tokenVertexId: Int) {
        _uiState.update { it.copy(selectedTokenVertexId = tokenVertexId) }
    }

    fun selectTokenAutFilter(filter: TokenAutFilter) {
        _uiState.update { it.copy(tokenAutFilter = filter) }
    }

    fun selectTokenAutomorphism(entryIndex: Int, animate: Boolean = true) {
        _uiState.update { state ->
            val maxIdx = ((state.tokenAnalysis?.entries?.size ?: 1) - 1).coerceAtLeast(0)
            state.copy(
                selectedTokenAutIndex = entryIndex.coerceIn(0, maxIdx),
                tokenAnimationTrigger = if (animate) state.tokenAnimationTrigger + 1 else state.tokenAnimationTrigger
            )
        }
    }

    fun triggerTokenAnimation() {
        _uiState.update { it.copy(tokenAnimationTrigger = it.tokenAnimationTrigger + 1) }
    }

    private fun recomputeTokenLab(baseGraph: MathGraph, k: Int, autoSelectNonInduced: Boolean) {
        tokenComputeJob?.cancel()
        val count = TokenGraphEngine.binomial(baseGraph.order, k)
        if (baseGraph.order < 2 || k < 1 || k >= baseGraph.order) {
            _uiState.update {
                it.copy(
                    tokenBaseGraph = baseGraph,
                    tokenK = k,
                    tokenAnalysis = null,
                    isComputingToken = false,
                    tokenErrorMessage = "Need at least 2 vertices and 1 ≤ k ≤ n − 1."
                )
            }
            return
        }
        if (count > TokenGraphEngine.MAX_TOKEN_VERTICES) {
            _uiState.update {
                it.copy(
                    tokenBaseGraph = baseGraph,
                    tokenK = k,
                    tokenAnalysis = null,
                    isComputingToken = false,
                    tokenErrorMessage = "binom(${baseGraph.order}, $k) = $count vertices exceeds the interactive display cap (${TokenGraphEngine.MAX_TOKEN_VERTICES}). Try a smaller k or smaller graph."
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                tokenBaseGraph = baseGraph,
                tokenK = k,
                isComputingToken = true,
                tokenErrorMessage = null
            )
        }

        tokenComputeJob = viewModelScope.launch {
            val analysis = withContext(Dispatchers.Default) {
                TokenGraphEngine.analyzeTokenGraph(baseGraph, k)
            }
            _uiState.update { state ->
                val defaultEntryIdx = if (analysis != null) {
                    val nonInd = if (autoSelectNonInduced) {
                        analysis.entries.indexOfFirst { it.classification == TokenAutomorphismClass.NON_INDUCED }
                    } else -1
                    val comp = analysis.entries.indexOfFirst { it.classification == TokenAutomorphismClass.COMPLEMENT_INDUCED }
                    when {
                        nonInd >= 0 -> nonInd
                        comp >= 0 -> comp
                        analysis.entries.size > 1 -> 1
                        else -> 0
                    }
                } else 0
                state.copy(
                    tokenAnalysis = analysis,
                    selectedTokenVertexId = analysis?.tokenGraph?.vertices?.firstOrNull()?.id,
                    selectedTokenAutIndex = defaultEntryIdx,
                    tokenAutFilter = TokenAutFilter.ALL,
                    isComputingToken = false,
                    tokenErrorMessage = if (analysis == null) "Could not construct token graph." else null
                )
            }
        }
    }

    // endregion

    // region Group Lab Actions

    fun selectComposeLeft(index: Int) {
        _uiState.update { state ->
            val max = (state.groupInfo.automorphisms.size - 1).coerceAtLeast(0)
            state.copy(
                composeLeftIndex = index.coerceIn(0, max),
                groupAnimationTrigger = state.groupAnimationTrigger + 1
            )
        }
    }

    fun selectComposeRight(index: Int) {
        _uiState.update { state ->
            val max = (state.groupInfo.automorphisms.size - 1).coerceAtLeast(0)
            state.copy(
                composeRightIndex = index.coerceIn(0, max),
                groupAnimationTrigger = state.groupAnimationTrigger + 1
            )
        }
    }

    fun selectCayleyPair(leftIndex: Int, rightIndex: Int) {
        _uiState.update { state ->
            val max = (state.groupInfo.automorphisms.size - 1).coerceAtLeast(0)
            state.copy(
                composeLeftIndex = leftIndex.coerceIn(0, max),
                composeRightIndex = rightIndex.coerceIn(0, max),
                groupAnimationTrigger = state.groupAnimationTrigger + 1
            )
        }
    }

    fun triggerGroupAnimation() {
        _uiState.update { it.copy(groupAnimationTrigger = it.groupAnimationTrigger + 1) }
    }

    // endregion

    // region Glossary Actions

    fun updateGlossaryQuery(query: String) {
        _uiState.update { it.copy(glossaryQuery = query) }
    }

    fun selectGlossaryCategory(category: GlossaryCategory?) {
        _uiState.update { it.copy(glossaryCategory = category) }
    }

    fun toggleShowPinnedOnly() {
        _uiState.update { it.copy(showPinnedOnly = !it.showPinnedOnly) }
    }

    fun togglePinGlossaryEntry(id: String) {
        _uiState.update { state ->
            val updated = if (id in state.pinnedGlossaryIds) {
                state.pinnedGlossaryIds - id
            } else {
                state.pinnedGlossaryIds + id
            }
            state.copy(pinnedGlossaryIds = updated)
        }
    }

    fun openGlossaryEntry(id: String) {
        _uiState.update { state ->
            if (state.glossaryHistory.lastOrNull() == id) state
            else state.copy(glossaryHistory = state.glossaryHistory + id)
        }
    }

    fun popGlossaryEntry() {
        _uiState.update { state ->
            if (state.glossaryHistory.isEmpty()) state
            else state.copy(glossaryHistory = state.glossaryHistory.dropLast(1))
        }
    }

    fun clearGlossaryHistory() {
        _uiState.update { it.copy(glossaryHistory = emptyList()) }
    }

    // endregion
}
