package com.structura.app.ui.wizard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoadsAndCombosStep(
    state: WizardUiState,
    onUpdateState: (WizardUiState) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    var deadLoadText by remember(state.deadLoadKnPerM) {
        mutableStateOf(state.deadLoadKnPerM.toString())
    }
    var liveLoadText by remember(state.liveLoadKnPerM) {
        mutableStateOf(state.liveLoadKnPerM.toString())
    }
    var comboPreset by remember(state.loadComboPreset) {
        mutableStateOf(state.loadComboPreset)
    }

    val presets = listOf("ACI 318-08", "Eurocode 2", "BS 8110")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "الأحمال وتراكيب الأحمال",
            style = MaterialTheme.typography.titleLarge
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = deadLoadText,
                    onValueChange = { raw ->
                        deadLoadText = raw
                        raw.toDoubleOrNull()?.let { dl ->
                            onUpdateState(state.copy(deadLoadKnPerM = dl))
                        }
                    },
                    label = { Text("الحمل الميت (kN/m)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = liveLoadText,
                    onValueChange = { raw ->
                        liveLoadText = raw
                        raw.toDoubleOrNull()?.let { ll ->
                            onUpdateState(state.copy(liveLoadKnPerM = ll))
                        }
                    },
                    label = { Text("الحمل الحي (kN/m)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "كود التراكيب",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    presets.forEach { code ->
                        FilterChip(
                            selected = comboPreset == code,
                            onClick = {
                                comboPreset = code
                                onUpdateState(state.copy(loadComboPreset = code))
                            },
                            label = { Text(code) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f)
            ) {
                Text("السابق")
            }

            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f)
            ) {
                Text("التالي")
            }
        }
    }
}
