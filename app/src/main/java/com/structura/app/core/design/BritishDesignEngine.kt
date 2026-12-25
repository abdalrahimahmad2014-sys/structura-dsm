package com.structura.app.core.design

import com.structura.app.core.model.DesignCode
import kotlin.math.max
import kotlin.math.sqrt

class BritishDesignEngine(
    private val variant: DesignCode = DesignCode.BRITISH_BS_8110
) : StructuralDesignEngine {

    override val supportedCode: DesignCode = variant
    private val euroDelegate = Eurocode2DesignEngine(DesignCode.BRITISH_EN_1992)

    override fun designBeam(input: BeamDesignInput): DesignResult {
        if (variant == DesignCode.BRITISH_EN_1992) {
            return euroDelegate.designBeam(input)
        }
        val bMm = input.widthM * 1000.0
        val dMm = input.effectiveDepthM * 1000.0
        val fcu = input.concreteStrengthMpa
        val fy = input.steelYieldMpa
        val mNmm = kotlin.math.abs(input.momentKnM) * 1e6

        val k = mNmm / (bMm * dMm * dMm * fcu)
        val kPrime = 0.156
        val leverArmFactor = (0.5 + sqrt(max(0.0, 0.25 - k / 0.9))).coerceAtMost(0.95)
        val z = leverArmFactor * dMm
        val asReq = mNmm / (0.87 * fy * max(z, 1.0))
        val asMin = 0.0013 * bMm * dMm

        return DesignResult(
            elementId = input.elementId,
            code = supportedCode,
            longitudinalSteelMm2 = max(asReq, asMin),
            shearSteelRatioMm2PerM = 0.0,
            utilizationRatio = (k / kPrime).coerceAtLeast(0.0),
            notes = listOf("BS 8110: K'=0.156, 0.87*fy")
        )
    }

    override fun designColumn(input: ColumnDesignInput): DesignResult {
        if (variant == DesignCode.BRITISH_EN_1992) {
            return euroDelegate.designColumn(input)
        }
        val bhMm2 = input.widthM * input.depthM * 1e6
        val nN = kotlin.math.abs(input.axialKn) * 1000.0
        val fcu = input.concreteStrengthMpa
        val fy = input.steelYieldMpa

        val asReq = (nN - 0.4 * fcu * bhMm2) / max(0.75 * fy, 1.0)
        val asMin = 0.004 * bhMm2
        return DesignResult(
            elementId = input.elementId,
            code = supportedCode,
            longitudinalSteelMm2 = max(asReq, asMin),
            shearSteelRatioMm2PerM = nN / max(0.4 * fcu * bhMm2, 1.0),
            utilizationRatio = nN / max(0.4 * fcu * bhMm2, 1.0),
            notes = listOf("BS 8110 column baseline (0.4*fcu*Ac + 0.75*fy*Asc)")
        )
    }
}
