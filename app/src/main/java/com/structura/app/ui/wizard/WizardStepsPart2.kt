package com.structura.app.ui.wizard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.structura.app.core.model.FrameElementDef
import com.structura.app.core.model.FrameRole
import com.structura.app.core.model.FrameSectionDef
import com.structura.app.core.model.NodeDef

@Composable
fun MaterialsAndSectionsStep(
    state: ModelWizardUiState,
    onAddSection: (FrameSectionDef) -> Unit
) {
    var name by remember { mutableStateOf("B30x60") }
    var bText by remember { mutableStateOf("0.30") }
    var hText by remember { mutableStateOf("0.60") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("المواد المعرّفة: ${state.materials.joinToString { "${it.name} (${it.strengthValue})" }}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("المقطع") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = bText, onValueChange = { bText = it }, label = { Text("b") }, modifier = Modifier.weight(0.6f))
            OutlinedTextField(value = hText, onValueChange = { hText = it }, label = { Text("h") }, modifier = Modifier.weight(0.6f))
        }
        Button(onClick = {
            val b = bText.toDoubleOrNull() ?: return@Button
            val h = hText.toDoubleOrNull() ?: return@Button
            onAddSection(FrameSectionDef(name, name, b, h))
        }) { Text("إضافة مقطع") }

        state.frameSections.forEach { sec ->
            Text("• ${sec.name}: ${sec.width} × ${sec.depth}")
        }
    }
}

@Composable
fun ElementsAndRestraintsStep(
    state: ModelWizardUiState,
    onAddNode: (NodeDef) -> Unit,
    onAddElement: (FrameElementDef) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("العقد: ${state.nodes.size} | العناصر: ${state.elements.size}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val idx = state.nodes.size + 1
                onAddNode(NodeDef("N$idx", x = (idx - 1) * 5.0, y = 0.0, z = 0.0))
            }) { Text("+ عقدة") }

            Button(
                onClick = {
                    val n1 = state.nodes[state.nodes.size - 2].id
                    val n2 = state.nodes.last().id
                    val secId = state.frameSections.first().id
                    val eid = "E${state.elements.size + 1}"
                    onAddElement(FrameElementDef(eid, n1, n2, secId, FrameRole.BEAM))
                },
                enabled = state.nodes.size >= 2 && state.frameSections.isNotEmpty()
            ) { Text("+ جائز") }
        }
    }
}
