package com.structura.app.verification

import com.structura.app.core.model.*
import com.structura.app.core.solver.*
import com.structura.app.ui.wizard.ModelWizardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class Application1VerificationTest {

    @Test
    fun app1_frame_equilibrium_and_csv_export() {
        val nodes = listOf(
            NodeDef("N1", 0.0, 0.0, 0.0, RestraintMask(true, true, true, true, true, true)),
            NodeDef("N2", 0.0, 0.0, 5.0, RestraintMask()),
            NodeDef("N3", 7.0, 0.0, 5.0, RestraintMask()),
            NodeDef("N4", 7.0, 0.0, 0.0, RestraintMask(true, true, true, true, true, true))
        )

        val sections = listOf(
            FrameSectionDef("COL_SEC", "Column 0.30x0.50", 0.30, 0.50),
            FrameSectionDef("BEAM_SEC", "Beam 0.30x0.60", 0.30, 0.60)
        )

        val elements = listOf(
            FrameElementDef("C1", "N1", "N2", "COL_SEC", FrameRole.COLUMN),
            FrameElementDef("B1", "N2", "N3", "BEAM_SEC", FrameRole.BEAM),
            FrameElementDef("C2", "N4", "N3", "COL_SEC", FrameRole.COLUMN)
        )

        val loads = listOf(
            NodalLoadDef("N2", fz = -120.0, loadType = LoadType.DEAD),
            NodalLoadDef("N3", fz = -120.0, loadType = LoadType.DEAD),
            NodalLoadDef("N2", fz = -60.0, loadType = LoadType.LIVE),
            NodalLoadDef("N3", fz = -60.0, loadType = LoadType.LIVE)
        )

        val state = ModelWizardUiState(
            settings = ProjectSettings(
                unitSystem = UnitSystem.METRIC_SI,
                designCode = DesignCode.ACI_318_08
            ),
            frameSections = sections,
            nodes = nodes,
            elements = elements,
            loadCombos = LoadComboGenerator.generateDefault(DesignCode.ACI_318_08)
        )

        val reports = AnalysisDesignPipeline.run(state = state, nodalLoads = loads)
        assertEquals(2, reports.size)

        val combo2 = reports.first { it.comboName == "1.2D+1.6L" }
        val expectedFz = 1.2 * (-240.0) + 1.6 * (-120.0)
        val sumRz = combo2.analysis.nodeResults.values.sumOf { it.reactionFz }
        assertTrue(abs(abs(sumRz) - abs(expectedFz)) <= abs(expectedFz) * 0.05)

        val csv = ResultsCsvExporter.export(reports)
        assertTrue(csv.contains("1.2D+1.6L,ACI_318_08,B1"))
    }
}
