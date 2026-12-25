package com.structura.app.core.model

enum class MaterialType { CONCRETE, STEEL_REBAR, STEEL_SECTION }

data class MaterialDef(
    val id: String,
    val name: String,
    val type: MaterialType,
    val elasticModulus: Double,
    val density: Double,
    val strengthValue: Double
)

data class FrameSectionDef(
    val id: String,
    val name: String,
    val width: Double,
    val depth: Double,
    val isNonPrismatic: Boolean = false,
    val endDepth: Double? = null,
    val rigidZoneFactor: Double = 1.0
)

data class SlabSectionDef(
    val id: String,
    val name: String,
    val thickness: Double,
    val modelingType: SlabModelingType = SlabModelingType.SHELL_THIN
)

enum class SlabModelingType { MEMBRANE, SHELL_THIN, RIBBED_HORDI }
