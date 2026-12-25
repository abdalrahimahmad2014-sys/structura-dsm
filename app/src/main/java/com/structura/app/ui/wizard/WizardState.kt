package com.structura.app.ui.wizard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.structura.app.core.model.*

data class ModelWizardUiState(
    val currentStep: Int = 0,
    val settings: ProjectSettings = ProjectSettings(),
    val xSpacingsText: String = "4.1, 5.2, 4.1",
    val ySpacingsText: String = "3.8, 4.9, 4.9, 3.8",
    val simpleStories: SimpleStoryData = SimpleStoryData(
        numberOfStories = 3,
        typicalStoryHeight = 3.6,
        bottomStoryHeight = 4.0
    ),
    val customStories: List<StoryDefinition> = emptyList(),
    val materials: List<MaterialDef> = defaultMaterials(),
    val frameSections: List<FrameSectionDef> = defaultSections(),
    val nodes: List<NodeDef> = emptyList(),
    val elements: List<FrameElementDef> = emptyList(),
    val loadCombos: List<LoadCombination> = LoadComboGenerator.generateDefault(DesignCode.ACI_318_08)
) {
    val activeStories: List<StoryDefinition>
        get() = if (settings.useSimpleStoryData && !settings.isStoryModeLockedCustom) {
            simpleStories.toStories()
        } else {
            customStories
        }
}

class ModelWizardViewModel {
    var uiState by mutableStateOf(ModelWizardUiState())
        private set

    fun selectStep(step: Int) {
        uiState = uiState.copy(currentStep = step.coerceIn(0, 4))
    }

    fun updateUnitSystem(unitSystem: UnitSystem) {
        uiState = uiState.copy(settings = uiState.settings.copy(unitSystem = unitSystem))
    }

    fun updateDesignCode(code: DesignCode) {
        uiState = uiState.copy(
            settings = uiState.settings.copy(designCode = code),
            loadCombos = LoadComboGenerator.generateDefault(code)
        )
    }

    fun updateGrids(xText: String, yText: String) {
        uiState = uiState.copy(xSpacingsText = xText, ySpacingsText = yText)
    }

    fun updateSimpleStories(count: Int, typicalH: Double, bottomH: Double) {
        if (uiState.settings.isStoryModeLockedCustom) return
        uiState = uiState.copy(
            simpleStories = SimpleStoryData(
                numberOfStories = count.coerceAtLeast(1),
                typicalStoryHeight = typicalH.coerceAtLeast(0.5),
                bottomStoryHeight = bottomH.coerceAtLeast(0.5)
            )
        )
    }

    fun convertStoriesToCustomIrreversible() {
        val current = uiState.activeStories
        uiState = uiState.copy(
            customStories = current,
            settings = uiState.settings.copy(
                useSimpleStoryData = false,
                isStoryModeLockedCustom = true
            )
        )
    }

    fun addFrameSection(section: FrameSectionDef) {
        uiState = uiState.copy(frameSections = uiState.frameSections + section)
    }

    fun addNode(node: NodeDef) {
        uiState = uiState.copy(nodes = uiState.nodes + node)
    }

    fun addElement(element: FrameElementDef) {
        uiState = uiState.copy(elements = uiState.elements + element)
    }

    private companion object {
        fun defaultMaterials() = listOf(
            MaterialDef("C_MAIN", "Concrete", MaterialType.CONCRETE, 22000.0, 24.0, 22.0),
            MaterialDef("REBAR_400", "Rebar fy400", MaterialType.STEEL_REBAR, 200000.0, 78.5, 400.0)
        )

        fun defaultSections() = listOf(
            FrameSectionDef("B25x60", "Beam 25x60", 0.25, 0.60),
            FrameSectionDef("C30x30", "Col 30x30", 0.30, 0.30)
        )
    }
}
