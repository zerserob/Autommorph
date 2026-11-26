package com.example

import com.example.data.GlossaryRepository
import com.example.engine.AutomorphismEngine
import com.example.engine.TokenGraphEngine
import com.example.model.PresetGraphs
import com.example.model.TokenAutomorphismClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomorphismEngineTest {

    @Test
    fun cycle4HasD4Order8AndOrbitStabilizerHolds() {
        val c4 = PresetGraphs.cycle4()
        val group = AutomorphismEngine.computeAutomorphismGroup(c4)
        assertEquals(8, group.groupOrder)
        assertEquals("D₄", group.groupName)
        assertFalse(group.isAbelian)
        assertTrue(group.isVertexTransitive)
        assertTrue(group.isEdgeTransitive)

        // Orbit-Stabilizer verification for every vertex
        for (v in c4.vertices) {
            val orb = group.orbitOf(v.id)
            val stab = group.stabilizerOf(v.id)
            assertEquals(group.groupOrder, orb.size * stab.size)
        }
    }

    @Test
    fun tokenGraphF2OfC4BreaksEqualityWith48Vs16Automorphisms() {
        val c4 = PresetGraphs.cycle4()
        val analysis = TokenGraphEngine.analyzeTokenGraph(c4, k = 2)
        assertNotNull(analysis)
        analysis!!

        // F_2(C_4) ≅ K_{2,4}: 6 vertices, 8 edges, |Aut| = 2 * 4! = 48
        assertEquals(6, analysis.tokenGraph.order)
        assertEquals(8, analysis.tokenGraph.size)
        assertEquals(8, analysis.baseGroup.groupOrder)
        assertTrue(analysis.hasComplementAutomorphism)
        assertEquals(16, analysis.expectedMinimalOrder)
        assertEquals(48, analysis.tokenGroup.groupOrder)
        assertEquals(32, analysis.nonInducedCount)

        val inducedCount = analysis.entries.count { it.classification == TokenAutomorphismClass.INDUCED }
        val compCount = analysis.entries.count { it.classification == TokenAutomorphismClass.COMPLEMENT_INDUCED }
        assertEquals(8, inducedCount)
        assertEquals(8, compCount)
    }

    @Test
    fun tokenGraphF2OfP4IncludesComplementAndNoNonInduced() {
        val p4 = PresetGraphs.path4()
        val analysis = TokenGraphEngine.analyzeTokenGraph(p4, k = 2)!!
        assertEquals(2, analysis.baseGroup.groupOrder)
        assertTrue(analysis.hasComplementAutomorphism)
        assertEquals(4, analysis.expectedMinimalOrder)
        assertEquals(4, analysis.tokenGroup.groupOrder)
        assertEquals(0, analysis.nonInducedCount)
        assertFalse(analysis.baseInvariants.hasInducedC4)
        assertFalse(analysis.baseInvariants.hasInducedDiamond)
    }

    @Test
    fun tokenGraphF2OfC5HasExactOrder10AllInduced() {
        val c5 = PresetGraphs.cycle5()
        val analysis = TokenGraphEngine.analyzeTokenGraph(c5, k = 2)!!
        assertEquals(10, analysis.tokenGraph.order)
        assertEquals(10, analysis.baseGroup.groupOrder)
        assertFalse(analysis.hasComplementAutomorphism)
        assertEquals(10, analysis.tokenGroup.groupOrder)
        assertEquals(0, analysis.nonInducedCount)
    }

    @Test
    fun canonicalGraphOrdersAndObstructionsAreExact() {
        // Diamond K_4 - e: Aut ≅ V_4 (order 4), has induced diamond, no induced C_4
        val diamond = PresetGraphs.diamond()
        val dGroup = AutomorphismEngine.computeAutomorphismGroup(diamond)
        val dInv = AutomorphismEngine.computeInvariants(diamond)
        assertEquals(4, dGroup.groupOrder)
        assertTrue(dGroup.isAbelian)
        assertTrue(dInv.hasInducedDiamond)
        assertFalse(dInv.hasInducedC4)

        // Asymmetric Tree T_7: Aut = {id} (order 1)
        val t7 = PresetGraphs.asymmetricTree7()
        assertEquals(1, AutomorphismEngine.computeAutomorphismGroup(t7).groupOrder)

        // Cube Q_3: order 48
        val q3 = PresetGraphs.cubeQ3()
        assertEquals(48, AutomorphismEngine.computeAutomorphismGroup(q3).groupOrder)

        // Petersen graph: Aut ≅ S_5 (order 120), C_4- and diamond-free
        val petersen = PresetGraphs.petersen()
        val pGroup = AutomorphismEngine.computeAutomorphismGroup(petersen)
        val pInv = AutomorphismEngine.computeInvariants(petersen)
        assertEquals(120, pGroup.groupOrder)
        assertEquals("S₅", pGroup.groupName)
        assertFalse(pInv.hasInducedC4)
        assertFalse(pInv.hasInducedDiamond)
    }

    @Test
    fun glossaryCrossReferencesAreAllValid() {
        val allIds = GlossaryRepository.entries.map { it.id }.toSet()
        assertTrue(allIds.size >= 40)
        assertTrue("automorphism" in allIds)
        assertTrue("adjacency_matrix" in allIds)
        assertTrue("token_graph" in allIds)
        assertTrue(GlossaryRepository.search("Adjacency Matrix", null).any { it.id == "adjacency_matrix" })
        assertTrue(GlossaryRepository.search("Automorphism", null).any { it.id == "automorphism" })
        assertTrue(GlossaryRepository.search("Token Graph", null).any { it.id == "token_graph" })
        for (entry in GlossaryRepository.entries) {
            for (relId in entry.relatedIds) {
                assertTrue("Broken glossary reference '$relId' in '${entry.id}'", relId in allIds)
            }
        }
    }
}
