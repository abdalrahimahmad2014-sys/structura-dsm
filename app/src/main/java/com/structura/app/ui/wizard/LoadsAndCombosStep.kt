package com.structura.app.ui.wizard
import androidx.compose.ui.Modifier

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun LoadsAndCombosStep(state: ModelWizardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("الكود النشط: ${state.settings.designCode.label}", style = MaterialTheme.typography.titleMedium)
        Text("تراكيب الأحمال المولّدة:")
        state.loadCombos.forEach { combo ->
            val summary = combo.factors.entries.joinToString(" + ") { "${it.value}*${it.key.name}" }
            ElevatedCard {
                Column(Modifier.padding(12.dp)) {
                    Text(combo.name, style = MaterialTheme.typography.titleSmall)
                    Text(summary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
