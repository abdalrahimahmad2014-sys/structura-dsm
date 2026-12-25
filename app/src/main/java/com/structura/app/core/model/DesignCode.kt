package com.structura.app.core.model

enum class UnitSystem(val label: String) {
    METRIC_SI("Metric SI (kN, m, MPa)"),
    IMPERIAL("Imperial (kip, ft, ksi)")
}

enum class DesignCode(val label: String, val concreteLabel: String) {
    ACI_318_08("ACI 318-08", "f'c (MPa / ksi)"),
    EUROCODE_2("Eurocode 2 (EN 1992-1-1)", "fck (MPa)"),
    BRITISH_BS_8110("British BS 8110", "fcu (MPa)"),
    BRITISH_EN_1992("British BS EN 1992", "fck (MPa)")
}

data class ProjectSettings(
    val schemaVersion: Int = 1,
    val unitSystem: UnitSystem = UnitSystem.METRIC_SI,
    val designCode: DesignCode = DesignCode.ACI_318_08,
    val useSimpleStoryData: Boolean = true,
    val isStoryModeLockedCustom: Boolean = false
)
