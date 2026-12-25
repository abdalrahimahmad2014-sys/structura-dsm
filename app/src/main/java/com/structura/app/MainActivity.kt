package com.structura.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import com.structura.app.data.ProjectStorageCodec
import com.structura.app.ui.wizard.EtabsWizardScreen
import com.structura.app.ui.wizard.ModelWizardViewModel

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val vm = remember { ModelWizardViewModel() }
                EtabsWizardScreen(
                    vm = vm,
                    onRunAnalysis = { state ->
                        ProjectStorageCodec.saveSettings(applicationContext, state.settings)
                    }
                )
            }
        }
    }
}
