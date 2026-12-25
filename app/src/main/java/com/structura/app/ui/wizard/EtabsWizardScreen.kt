package com.structura.app.ui.wizard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EtabsWizardScreen(
    vm: ModelWizardViewModel,
    onRunAnalysis: (ModelWizardUiState) -> Unit,
    modifier: Modifier = Modifier
) {
    val state = vm.uiState
    val steps = listOf("1. الوحدات/الكود", "2. الشبكات", "3. المواد/المقاطع", "4. العناصر", "5. الأحمال")

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = { Text("Structura — معالج النمذجة") })
                ScrollableTabRow(selectedTabIndex = state.currentStep) {
                    steps.forEachIndexed { index, label ->
                        Tab(
                            selected = state.currentStep == index,
                            onClick = { vm.selectStep(index) },
                            text = { Text(label) }
                        )
                    }
                }
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { vm.selectStep(state.currentStep - 1) },
                    enabled = state.currentStep > 0
                ) { Text("السابق") }

                if (state.currentStep < steps.lastIndex) {
                    Button(onClick = { vm.selectStep(state.currentStep + 1) }) {
                        Text("التالي")
                    }
                } else {
                    Button(onClick = { onRunAnalysis(state) }) {
                        Text("تحليل وتصميم")
                    }
                }
            }
        },
        modifier = modifier
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            when (state.currentStep) {
                0 -> UnitsAndCodeStep(state, vm::updateUnitSystem, vm::updateDesignCode)
                1 -> GridsAndStoriesStep(
                    state = state,
                    onGridsChanged = vm::updateGrids,
                    onSimpleStoriesChanged = vm::updateSimpleStories,
                    onConvertToCustom = vm::convertStoriesToCustomIrreversible
                )
                2 -> MaterialsAndSectionsStep(state, vm::addFrameSection)
                3 -> ElementsAndRestraintsStep(state, vm::addNode, vm::addElement)
                else -> LoadsAndCombosStep(state)
            }
        }
    }
}
