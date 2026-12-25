package com.structura.app.ui.wizard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.structura.app.core.model.DesignCode
import com.structura.app.core.model.UnitSystem

@Composable
fun UnitsAndCodeStep(
    state: ModelWizardUiState,
    onUnitChange: (UnitSystem) -> Unit,
    onCodeChange: (DesignCode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("نظام الوحدات", style = MaterialTheme.typography.titleMedium)
        UnitSystem.entries.forEach { unit ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                RadioButton(
                    selected = state.settings.unitSystem == unit,
                    onClick = { onUnitChange(unit) }
                )
                Text(unit.label)
            }
        }

        HorizontalDivider()
        Text("كود التصميم الإنشائي", style = MaterialTheme.typography.titleMedium)
        DesignCode.entries.forEach { code ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                RadioButton(
                    selected = state.settings.designCode == code,
                    onClick = { onCodeChange(code) }
                )
                Text("${code.label} — ${code.concreteLabel}")
            }
        }
    }
}

@Composable
fun GridsAndStoriesStep(
    state: ModelWizardUiState,
    onGridsChanged: (String, String) -> Unit,
    onSimpleStoriesChanged: (Int, Double, Double) -> Unit,
    onConvertToCustom: () -> Unit
) {
    var countText by remember(state.simpleStories.numberOfStories) {
        mutableStateOf(state.simpleStories.numberOfStories.toString())
    }
    var typText by remember(state.simpleStories.typicalStoryHeight) {
        mutableStateOf(state.simpleStories.typicalStoryHeight.toString())
    }
    var botText by remember(state.simpleStories.bottomStoryHeight) {
        mutableStateOf(state.simpleStories.bottomStoryHeight.toString())
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = state.xSpacingsText,
            onValueChange = { onGridsChanged(it, state.ySpacingsText) },
            label = { Text("مسافات المحور X (م)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.ySpacingsText,
            onValueChange = { onGridsChanged(state.xSpacingsText, it) },
            label = { Text("مسافات المحور Y (م)") },
            modifier = Modifier.fillMaxWidth()
        )

        if (!state.settings.isStoryModeLockedCustom) {
            Text("Simple Story Data", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = countText,
                    onValueChange = {
                        countText = it
                        it.toIntOrNull()?.let { n ->
                            onSimpleStoriesChanged(n, state.simpleStories.typicalStoryHeight, state.simpleStories.bottomStoryHeight)
                        }
                    },
                    label = { Text("الطوابق") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = typText,
                    onValueChange = {
                        typText = it
                        it.toDoubleOrNull()?.let { h ->
                            onSimpleStoriesChanged(state.simpleStories.numberOfStories, h, state.simpleStories.bottomStoryHeight)
                        }
                    },
                    label = { Text("متكرر") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = botText,
                    onValueChange = {
                        botText = it
                        it.toDoubleOrNull()?.let { h ->
                            onSimpleStoriesChanged(state.simpleStories.numberOfStories, state.simpleStories.typicalStoryHeight, h)
                        }
                    },
                    label = { Text("أرضي") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedButton(onClick = onConvertToCustom) {
                Text("تحويل إلى Custom (غير عكسي)")
            }
        } else {
            AssistiveChip(
                onClick = {},
                label = { Text("الوضع الحالي: Custom (مقفل ولا يمكن الرجوع لـ Simple)") }
            )
        }
        Text("عدد الطوابق الفعّالة: ${state.activeStories.size}")
    }
}
