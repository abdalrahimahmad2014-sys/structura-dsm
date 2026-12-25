package com.structura.app.data

import android.content.Context
import com.structura.app.core.model.DesignCode
import com.structura.app.core.model.ProjectSettings
import com.structura.app.core.model.UnitSystem

object ProjectStorageCodec {
    private const val PREFS_NAME = "STRUCTURA_DATA"
    private const val KEY_SCHEMA = "schema_version"
    private const val KEY_UNIT = "unit_system"
    private const val KEY_CODE = "design_code"
    private const val KEY_STORY_LOCKED = "story_locked_custom"

    fun saveSettings(context: Context, settings: ProjectSettings) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SCHEMA, settings.schemaVersion)
            .putString(KEY_UNIT, settings.unitSystem.name)
            .putString(KEY_CODE, settings.designCode.name)
            .putBoolean(KEY_STORY_LOCKED, settings.isStoryModeLockedCustom)
            .apply()
    }

    fun loadSettings(context: Context): ProjectSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val unit = prefs.getString(KEY_UNIT, null)
            ?.let { runCatching { UnitSystem.valueOf(it) }.getOrNull() }
            ?: UnitSystem.METRIC_SI
        val code = prefs.getString(KEY_CODE, null)
            ?.let { runCatching { DesignCode.valueOf(it) }.getOrNull() }
            ?: DesignCode.ACI_318_08
        return ProjectSettings(
            schemaVersion = prefs.getInt(KEY_SCHEMA, 1),
            unitSystem = unit,
            designCode = code,
            useSimpleStoryData = !prefs.getBoolean(KEY_STORY_LOCKED, false),
            isStoryModeLockedCustom = prefs.getBoolean(KEY_STORY_LOCKED, false)
        )
    }
}
