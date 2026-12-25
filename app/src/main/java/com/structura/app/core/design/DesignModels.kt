package com.structura.app.core.design

import com.structura.app.core.model.DesignCode

data class BeamDesignInput(
    val elementId: String,
    val widthM: Double,
    val totalDepthM: Double,
    val effectiveDepthM: Double,
    val concreteStrengthMpa: Double,
    val steelYieldMpa: Double,
    val momentKnM: Double,
    val shearKn: Double
)

data class ColumnDesignInput(
    val elementId: String,
    val widthM: Double,
    val depthM: Double,
    val concreteStrengthMpa: Double,
    val steelYieldMpa: Double,
    val axialKn: Double,
    val momentXKnM: Double,
    val momentYKnM: Double
)

data class DesignResult(
    val elementId: String,
    val code: DesignCode,
    val longitudinalSteelMm2: Double,
    val shearSteelRatioMm2PerM: Double,
    val utilizationRatio: Double,
    val notes: List<String> = emptyList()
)

interface StructuralDesignEngine {
    val supportedCode: DesignCode
    fun designBeam(input: BeamDesignInput): DesignResult
    fun designColumn(input: ColumnDesignInput): DesignResult
}
