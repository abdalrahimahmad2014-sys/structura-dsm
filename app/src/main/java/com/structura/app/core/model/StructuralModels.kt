package com.structura.app.core.model

data class NodeDef(
    val id: String,
    val x: Double,
    val y: Double,
    val z: Double,
    val restraints: RestraintMask = RestraintMask()
)

data class RestraintMask(
    val ux: Boolean = false,
    val uy: Boolean = false,
    val uz: Boolean = false,
    val rx: Boolean = false,
    val ry: Boolean = false,
    val rz: Boolean = false
)

enum class FrameRole { COLUMN, BEAM, BRACE }

data class FrameElementDef(
    val id: String,
    val startNodeId: String,
    val endNodeId: String,
    val sectionId: String,
    val role: FrameRole,
    val localAxisAngleDeg: Double = 0.0,
    val startOffset: Double = 0.0,
    val endOffset: Double = 0.0
)

enum class LoadType { DEAD, LIVE, WALL_INTERNAL, WALL_EXTERNAL, PARAPET, WIND, SEISMIC }

data class LoadCombination(
    val name: String,
    val code: DesignCode,
    val factors: Map<LoadType, Double>
)
