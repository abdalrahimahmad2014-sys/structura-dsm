package com.structura.app.core.design

import com.structura.app.core.model.DesignCode
import kotlin.math.max
import kotlin.math.sqrt

class Aci318DesignEngine : StructuralDesignEngine {
    override val supportedCode: DesignCode = DesignCode.ACI_318_08

    override fun designBeam(input: BeamDesignInput): DesignResult {
        val bMm = input.widthM * 1000.0
        val dMm = input.effectiveDepthM * 1000.0
        val fc = input.concreteStrengthMpa
        val fy = input.steelYieldMpa
        val muNmm = kotlin.math.abs(input.momentKnM) * 1e6
        val phi = 0.90

        val rn = muNmm / (phi * bMm * dMm * dMm)
        val disc = max(0.0, 1.0 - (2.0 * rn) / (0.85 * fc))
        val rho = ((0.85 * fc) / fy) * (1.0 - sqrt(disc))
        val rhoMin = max(1.4 / fy, (0.25 * sqrt(fc)) / fy)
        val asMm2 = max(rho, rhoMin) * bMm * dMm

        val vcN = 0.17 * sqrt(fc) * bMm * dMm
        val vuN = kotlin.math.abs(input.shearKn) * 1000.0
        val phiV = 0.75
        val vsReq = max(0.0, (vuN / phiV) - vcN)
        val avPerS = if (vsReq > 0.0) (vsReq / (fy * dMm)) * 1000.0 else 0.0

        return DesignResult(
            elementId = input.elementId,
            code = supportedCode,
            longitudinalSteelMm2 = asMm2,
            shearSteelRatioMm2PerM = avPerS,
            utilizationRatio = (vuN / (phiV * max(vcN, 1.0))).coerceAtLeast(rho / max(rhoMin, 1e-6)),
            notes = listOf("ACI 318-08: phi_flex=0.90, phi_shear=0.75")
        )
    }

    override fun designColumn(input: ColumnDesignInput): DesignResult {
        val agMm2 = input.widthM * input.depthM * 1000.0 * 1000.0
        val puN = kotlin.math.abs(input.axialKn) * 1000.0
        val phi = 0.65
        val fc = input.concreteStrengthMpa
        val fy = input.steelYieldMpa

        val rhoMin = 0.01
        val asFromAxial = ((puN / phi) - 0.85 * fc * agMm2) / max(fy - 0.85 * fc, 1.0)
        val asMm2 = max(asFromAxial, rhoMin * agMm2)

        return DesignResult(
            elementId = input.elementId,
            code = supportedCode,
            longitudinalSteelMm2 = asMm2,
            shearSteelRatioMm2PerM = 0.0,
            utilizationRatio = asMm2 / (0.08 * agMm2),
            notes = listOf("ACI 318-08 tied column baseline (0.01 <= rho <= 0.08)")
        )
    }
}
