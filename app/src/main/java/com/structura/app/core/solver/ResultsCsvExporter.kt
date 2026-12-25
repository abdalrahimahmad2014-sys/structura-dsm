package com.structura.app.core.solver

object ResultsCsvExporter {
    fun export(reports: List<PipelineReport>): String {
        val sb = StringBuilder()
        sb.appendLine("Combo,Code,ElementId,Axial_kN,MaxShear_kN,MaxMoment_kNm,As_mm2,ShearRatio_mm2_m,Utilization")
        reports.forEach { report ->
            val designByElem = report.designs.associateBy { it.elementId }
            report.analysis.elementResults.values.forEach { force ->
                val d = designByElem[force.elementId]
                val axial = maxOf(kotlin.math.abs(force.axialStartKn), kotlin.math.abs(force.axialEndKn))
                sb.appendLine(
                    listOf(
                        report.comboName,
                        report.designCode.name,
                        force.elementId,
                        "%.3f".format(axial),
                        "%.3f".format(force.maxAbsShearKn),
                        "%.3f".format(force.maxAbsMomentKnM),
                        "%.1f".format(d?.longitudinalSteelMm2 ?: 0.0),
                        "%.2f".format(d?.shearSteelRatioMm2PerM ?: 0.0),
                        "%.3f".format(d?.utilizationRatio ?: 0.0)
                    ).joinToString(",")
                )
            }
        }
        return sb.toString()
    }
}

