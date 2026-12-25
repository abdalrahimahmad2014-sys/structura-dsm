package com.structura.app.core.solver

import com.structura.app.core.model.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

class DirectStiffnessSolver {

    fun solveCombination(
        combo: LoadCombination,
        nodes: List<NodeDef>,
        elements: List<FrameElementDef>,
        sections: Map<String, FrameSectionDef>,
        materials: Map<String, MaterialDef>,
        defaultConcreteMaterialId: String,
        nodalLoads: List<NodalLoadDef>
    ): AnalysisOutput {
        val warnings = mutableListOf<String>()
        if (nodes.isEmpty()) return AnalysisOutput(combo.name, emptyMap(), emptyMap(), listOf("No nodes defined"))

        val dofPerNode = 6
        val nodeIndex = nodes.mapIndexed { idx, n -> n.id to idx }.toMap()
        val totalDof = nodes.size * dofPerNode
        val kGlobal = Array(totalDof) { DoubleArray(totalDof) }
        val fGlobal = DoubleArray(totalDof)

        nodalLoads.forEach { load ->
            val factor = combo.factors[load.loadType] ?: 0.0
            val nIdx = nodeIndex[load.nodeId] ?: return@forEach
            val base = nIdx * dofPerNode
            fGlobal[base + 0] += load.fx * factor
            fGlobal[base + 1] += load.fy * factor
            fGlobal[base + 2] += load.fz * factor
            fGlobal[base + 3] += load.mx * factor
            fGlobal[base + 4] += load.my * factor
            fGlobal[base + 5] += load.mz * factor
        }

        val elemMaps = mutableListOf<Pair<FrameElementDef, IntArray>>()

        elements.forEach { elem ->
            val n1 = nodes.firstOrNull { it.id == elem.startNodeId }
            val n2 = nodes.firstOrNull { it.id == elem.endNodeId }
            val sec = sections[elem.sectionId]
            val mat = materials[defaultConcreteMaterialId]

            if (n1 == null || n2 == null || sec == null || mat == null) {
                warnings.add("Skipped element \${elem.id}: missing node, section, or material")
                return@forEach
            }

            val dx = n2.x - n1.x
            val dy = n2.y - n1.y
            val dz = n2.z - n1.z
            val length = sqrt(dx * dx + dy * dy + dz * dz)
            if (length < 1e-6) {
                warnings.add("Skipped zero-length element \${elem.id}")
                return@forEach
            }

            val effectiveLen = max(length - (elem.startOffset + elem.endOffset) * sec.rigidZoneFactor, length * 0.25)
            val eKnM2 = mat.elasticModulus * 1000.0
            val area = sec.width * sec.depth
            val iz = (sec.width * sec.depth * sec.depth * sec.depth) / 12.0
            val iy = (sec.depth * sec.width * sec.width * sec.width) / 12.0
            val jTorsion = 0.141 * minOf(sec.width, sec.depth).let { it * it * it * it }
            val gKnM2 = eKnM2 / (2.0 * (1.0 + 0.2))

            val kLocal = buildFrameLocalStiffness(eKnM2, gKnM2, area, jTorsion, iy, iz, effectiveLen)
            val tMat = buildTransformationMatrix(dx, dy, dz, length, elem.localAxisAngleDeg)

            val kt = multiplyMat(transpose(tMat), kLocal)
            val kElem = multiplyMat(kt, tMat)

            val i1 = nodeIndex.getValue(n1.id) * dofPerNode
            val i2 = nodeIndex.getValue(n2.id) * dofPerNode
            val map = IntArray(12) { idx -> if (idx < 6) i1 + idx else i2 + (idx - 6) }

            for (r in 0 until 12) {
                for (c in 0 until 12) {
                    kGlobal[map[r]][map[c]] += kElem[r][c]
                }
            }
            elemMaps.add(elem to map)
        }

        val penalty = 1e14
        nodes.forEachIndexed { idx, node ->
            val base = idx * dofPerNode
            val flags = listOf(
                node.restraints.ux, node.restraints.uy, node.restraints.uz,
                node.restraints.rx, node.restraints.ry, node.restraints.rz
            )
            flags.forEachIndexed { dofOffset, isRestrained ->
                if (isRestrained) {
                    kGlobal[base + dofOffset][base + dofOffset] += penalty
                }
            }
        }

        val displacements = try {
            LinearSystemSolver.solve(kGlobal, fGlobal)
        } catch (ex: IllegalArgumentException) {
            warnings.add("Solver error: \${ex.message}")
            DoubleArray(totalDof)
        }

        val nodeResults = nodes.mapIndexed { idx, node ->
            val base = idx * dofPerNode
            node.id to NodeAnalysisResult(
                nodeId = node.id,
                dx = displacements[base + 0],
                dy = displacements[base + 1],
                dz = displacements[base + 2],
                rx = displacements[base + 3],
                ry = displacements[base + 4],
                rz = displacements[base + 5],
                reactionFx = if (node.restraints.ux) -displacements[base + 0] * penalty else 0.0,
                reactionFy = if (node.restraints.uy) -displacements[base + 1] * penalty else 0.0,
                reactionFz = if (node.restraints.uz) -displacements[base + 2] * penalty else 0.0,
                reactionMx = if (node.restraints.rx) -displacements[base + 3] * penalty else 0.0,
                reactionMy = if (node.restraints.ry) -displacements[base + 4] * penalty else 0.0,
                reactionMz = if (node.restraints.rz) -displacements[base + 5] * penalty else 0.0
            )
        }.toMap()

        val elementResults = elemMaps.associate { (elem, map) ->
            val n1 = nodes.first { it.id == elem.startNodeId }
            val n2 = nodes.first { it.id == elem.endNodeId }
            val sec = sections.getValue(elem.sectionId)
            val mat = materials.getValue(defaultConcreteMaterialId)
            val dx = n2.x - n1.x
            val dy = n2.y - n1.y
            val dz = n2.z - n1.z
            val length = sqrt(dx * dx + dy * dy + dz * dz)
            val effectiveLen = max(length - (elem.startOffset + elem.endOffset) * sec.rigidZoneFactor, length * 0.25)

            val eKnM2 = mat.elasticModulus * 1000.0
            val area = sec.width * sec.depth
            val iz = (sec.width * sec.depth * sec.depth * sec.depth) / 12.0
            val iy = (sec.depth * sec.width * sec.width * sec.width) / 12.0
            val jTorsion = 0.141 * minOf(sec.width, sec.depth).let { it * it * it * it }
            val gKnM2 = eKnM2 / (2.0 * (1.0 + 0.2))

            val kLocal = buildFrameLocalStiffness(eKnM2, gKnM2, area, jTorsion, iy, iz, effectiveLen)
            val tMat = buildTransformationMatrix(dx, dy, dz, length, elem.localAxisAngleDeg)

            val uGlobal = DoubleArray(12) { i -> displacements[map[i]] }
            val uLocal = multiplyMatVec(tMat, uGlobal)
            val fLocal = multiplyMatVec(kLocal, uLocal)

            val nStart = -fLocal[0]
            val nEnd = fLocal[6]
            val vStart = -fLocal[1]
            val vEnd = fLocal[7]
            val mStart = -fLocal[5]
            val mEnd = fLocal[11]

            elem.id to ElementForceResult(
                elementId = elem.id,
                axialStartKn = nStart,
                axialEndKn = nEnd,
                shearYStartKn = vStart,
                shearYEndKn = vEnd,
                momentZStartKnM = mStart,
                momentZEndKnM = mEnd,
                maxAbsMomentKnM = max(abs(mStart), abs(mEnd)),
                maxAbsShearKn = max(abs(vStart), abs(vEnd))
            )
        }

        return AnalysisOutput(
            comboName = combo.name,
            nodeResults = nodeResults,
            elementResults = elementResults,
            warnings = warnings
        )
    }

    private fun buildFrameLocalStiffness(
        e: Double, g: Double, a: Double, j: Double, iy: Double, iz: Double, l: Double
    ): Array<DoubleArray> {
        val k = Array(12) { DoubleArray(12) }
        val eal = e * a / l
        val gjl = g * j / l
        val eiz12 = 12.0 * e * iz / (l * l * l)
        val eiz6 = 6.0 * e * iz / (l * l)
        val eiz4 = 4.0 * e * iz / l
        val eiz2 = 2.0 * e * iz / l
        val eiy12 = 12.0 * e * iy / (l * l * l)
        val eiy6 = 6.0 * e * iy / (l * l)
        val eiy4 = 4.0 * e * iy / l
        val eiy2 = 2.0 * e * iy / l

        k[0][0] = eal; k[0][6] = -eal; k[6][0] = -eal; k[6][6] = eal
        k[3][3] = gjl; k[3][9] = -gjl; k[9][3] = -gjl; k[9][9] = gjl
        k[1][1] = eiz12; k[1][5] = eiz6; k[1][7] = -eiz12; k[1][11] = eiz6
        k[5][1] = eiz6; k[5][5] = eiz4; k[5][7] = -eiz6; k[5][11] = eiz2
        k[7][1] = -eiz12; k[7][5] = -eiz6; k[7][7] = eiz12; k[7][11] = -eiz6
        k[11][1] = eiz6; k[11][5] = eiz2; k[11][7] = -eiz6; k[11][11] = eiz4
        k[2][2] = eiy12; k[2][4] = -eiy6; k[2][8] = -eiy12; k[2][10] = -eiy6
        k[4][2] = -eiy6; k[4][4] = eiy4; k[4][8] = eiy6; k[4][10] = eiy2
        k[8][2] = -eiy12; k[8][4] = eiy6; k[8][8] = eiy12; k[8][10] = eiy6
        k[10][2] = -eiy6; k[10][4] = eiy2; k[10][8] = eiy6; k[10][10] = eiy4
        return k
    }

    private fun buildTransformationMatrix(
        dx: Double, dy: Double, dz: Double, length: Double, angleDeg: Double
    ): Array<DoubleArray> {
        val cx = dx / length
        val cy = dy / length
        val cz = dz / length
        val theta = Math.toRadians(angleDeg)

        val r3 = Array(3) { DoubleArray(3) }
        r3[0] = doubleArrayOf(cx, cy, cz)
        if (abs(cx) < 1e-6 && abs(cy) < 1e-6) {
            r3[1] = doubleArrayOf(cos(theta), sin(theta), 0.0)
        } else {
            val horiz = sqrt(cx * cx + cy * cy)
            r3[1] = doubleArrayOf(-cy / horiz, cx / horiz, 0.0)
        }
        r3[2] = doubleArrayOf(
            r3[0][1] * r3[1][2] - r3[0][2] * r3[1][1],
            r3[0][2] * r3[1][0] - r3[0][0] * r3[1][2],
            r3[0][0] * r3[1][1] - r3[0][1] * r3[1][0]
        )

        val t = Array(12) { DoubleArray(12) }
        val blocks = listOf(0, 3, 6, 9)
        for (b in blocks) {
            for (i in 0 until 3) {
                for (j in 0 until 3) {
                    t[b + i][b + j] = r3[i][j]
                }
            }
        }
        return t
    }

    private fun transpose(m: Array<DoubleArray>): Array<DoubleArray> =
        Array(m[0].size) { c -> DoubleArray(m.size) { r -> m[r][c] } }

    private fun multiplyMat(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val r = a.size
        val m = b.size
        val c = b[0].size
        val out = Array(r) { DoubleArray(c) }
        for (i in 0 until r) {
            for (k in 0 until m) {
                val aik = a[i][k]
                if (aik != 0.0) {
                    for (j in 0 until c) out[i][j] += aik * b[k][j]
                }
            }
        }
        return out
    }

    private fun multiplyMatVec(a: Array<DoubleArray>, v: DoubleArray): DoubleArray =
        DoubleArray(a.size) { i ->
            var s = 0.0
            for (j in v.indices) s += a[i][j] * v[j]
            s
        }
}
