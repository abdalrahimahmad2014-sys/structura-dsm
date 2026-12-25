package com.structura.app.core.solver

import com.structura.app.core.model.LoadType

data class NodalLoadDef(
    val nodeId: String,
    val fx: Double = 0.0,
    val fy: Double = 0.0,
    val fz: Double = 0.0,
    val mx: Double = 0.0,
    val my: Double = 0.0,
    val mz: Double = 0.0,
    val loadType: LoadType = LoadType.DEAD
)

data class NodeAnalysisResult(
    val nodeId: String,
    val dx: Double,
    val dy: Double,
    val dz: Double,
    val rx: Double,
    val ry: Double,
    val rz: Double,
    val reactionFx: Double,
    val reactionFy: Double,
    val reactionFz: Double,
    val reactionMx: Double,
    val reactionMy: Double,
    val reactionMz: Double
)

data class ElementForceResult(
    val elementId: String,
    val axialStartKn: Double,
    val axialEndKn: Double,
    val shearYStartKn: Double,
    val shearYEndKn: Double,
    val momentZStartKnM: Double,
    val momentZEndKnM: Double,
    val maxAbsMomentKnM: Double,
    val maxAbsShearKn: Double
)

data class AnalysisOutput(
    val comboName: String,
    val nodeResults: Map<String, NodeAnalysisResult>,
    val elementResults: Map<String, ElementForceResult>,
    val warnings: List<String> = emptyList()
)
