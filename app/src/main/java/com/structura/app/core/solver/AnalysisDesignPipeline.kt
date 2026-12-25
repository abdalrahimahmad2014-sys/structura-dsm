package com.structura.app.core.solver

import com.structura.app.core.design.*
import com.structura.app.core.model.*
import com.structura.app.ui.wizard.ModelWizardUiState
import kotlin.math.max

data class PipelineReport(
    val comboName: String,
    val designCode: DesignCode,
    val analysis: AnalysisOutput,
    val designs: List<DesignResult>
)

object AnalysisDesignPipeline {
    fun run(
        state: ModelWizardUiState,
        nodalLoads: List<NodalLoadDef>,
        concreteMaterialId: String = "C_MAIN",
        rebarMaterialId: String = "REBAR_400",
        coverM: Double = 0.04
    ): List<PipelineReport> {
        val solver = DirectStiffnessSolver()
        val designEngine = DesignEngineFactory.create(state.settings.designCode)

        val sectionsMap = state.frameSections.associateBy { it.id }
        val materialsMap = state.materials.associateBy { it.id }
        val concreteStrength = materialsMap[concreteMaterialId]?.strengthValue ?: 25.0
        val rebarYield = materialsMap[rebarMaterialId]?.strengthValue ?: 400.0

        return state.loadCombos.map { combo ->
            val analysis = solver.solveCombination(
                combo = combo,
                nodes = state.nodes,
                elements = state.elements,
                sections = sectionsMap,
                materials = materialsMap,
                defaultConcreteMaterialId = concreteMaterialId,
                nodalLoads = nodalLoads
            )

            val designs = state.elements.mapNotNull { elem ->
                val sec = sectionsMap[elem.sectionId] ?: return@mapNotNull null
                val force = analysis.elementResults[elem.id] ?: return@mapNotNull null

                when (elem.role) {
                    FrameRole.BEAM, FrameRole.BRACE -> designEngine.designBeam(
                        BeamDesignInput(
                            elementId = elem.id,
                            widthM = sec.width,
                            totalDepthM = sec.depth,
                            effectiveDepthM = max(sec.depth - coverM, sec.depth * 0.8),
                            concreteStrengthMpa = concreteStrength,
                            steelYieldMpa = rebarYield,
                            momentKnM = force.maxAbsMomentKnM,
                            shearKn = force.maxAbsShearKn
                        )
                    )
                    FrameRole.COLUMN -> designEngine.designColumn(
                        ColumnDesignInput(
                            elementId = elem.id,
                            widthM = sec.width,
                            depthM = sec.depth,
                            concreteStrengthMpa = concreteStrength,
                            steelYieldMpa = rebarYield,
                            axialKn = max(kotlin.math.abs(force.axialStartKn), kotlin.math.abs(force.axialEndKn)),
                            momentXKnM = force.maxAbsMomentKnM,
                            momentYKnM = 0.0
                        )
                    )
                }
            }

            PipelineReport(
                comboName = combo.name,
                designCode = state.settings.designCode,
                analysis = analysis,
                designs = designs
            )
        }
    }
}
