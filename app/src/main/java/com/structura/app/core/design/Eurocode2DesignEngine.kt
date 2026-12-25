package com.structura.app.core.design

import com.structura.app.core.model.DesignCode
import kotlin.math.max
import kotlin.math.sqrt

class Eurocode2DesignEngine(
    override val supportedCode: DesignCode = DesignCode.EUROCODE_2
) : StructuralDesignEngine {

    private val gammaC = 1.5
    private val gammaS = 1.15
    private val alphaCc = 1.0

    override fun designBeam(input: BeamDesignInput): DesignResult {
        val bMm = input.widthM * 1000.0
        val dMm = input.effectiveDepthM * 1000.0
        val fcd = (alphaCc * input.concreteStrengthMpa) / gammaC
        val fyd = input.steelYieldMpa / gammaS
        val mEdNmm = kotlin.math.abs(input.momentKnM) * 1e6

        val k = (mEdNmm / (bMm * dMm * dMm * fcd)).coerceAtMost(0.167)
        val z = dMm * (0.5 + sqrt(max(0.0, 0.25 - k / 1.134))).coerceAtMost(0.95 * dMm)
        val asReq = mEdNmm / (fyd * max(z, 1.0))
        val asMin = max(0.26 * (Math.cbrt(input.concreteStrengthMpa) / input.steelYieldMpa), 0.0013) * bMm * dMm

        return DesignResult(
            elementId = input.elementId,
            code = supportedCode,
            longitudinalSteelMm2 = max(asReq, asMin),
            shearSteelRatioMm2PerM = 0.0,
            utilizationRatio = (k / 0.167).coerceAtLeast(0.0),
            notes = listOf("EN 1992-1-1: gamma_c=1.5, gamma_s=1.15")
        )
    }

    override fun designColumn(input: ColumnDesignInput): DesignResult {
        val acMm2 = input.widthM * input.depthM * 1e6
        val nEdN = kotlin.math.abs(input.axialKn) * 1000.0
        val fcd = (alphaCc * input.concreteStrengthMpa) / gammaC
        val fyd = input.steelYieldMpa / gammaS

        val asReq = (nEdN - 0.567 * fcd * acMm2) / max(fyd, 1.0)
        val asMin = 0.002 * acMm2
        return DesignResult(
            elementId = input.elementId,
            code = supportedCode,
            longitudinalSteelMm2 = max(asReq, asMin),
            shearSteelRatioMm2PerM = 0.0,
            utilizationRatio = (nEdN / max(0.567 * fcd * acMm2, 1.0)),
            notes = listOf("EN 1992-1-1 column baseline")
        )
    }
}
