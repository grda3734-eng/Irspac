package com.reza.irspace.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.irSettings by preferencesDataStore(name = "irspace_settings")

enum class AppAppearance { SYSTEM, DARK, LIGHT }

class SettingsStore(private val context: Context) {
    private val appearanceKey = stringPreferencesKey("appearance")
    private val languageKey = stringPreferencesKey("language")

    val appearance: Flow<AppAppearance> = context.irSettings.data.map {
        runCatching { AppAppearance.valueOf(it[appearanceKey] ?: "SYSTEM") }.getOrDefault(AppAppearance.SYSTEM)
    }
    val language: Flow<String> = context.irSettings.data.map { it[languageKey] ?: "fa" }

    suspend fun setAppearance(value: AppAppearance) {
        context.irSettings.edit { it[appearanceKey] = value.name }
    }
    suspend fun setLanguage(value: String) {
        // Persian is the only fully translated language in this build.
        context.irSettings.edit { it[languageKey] = if (value == "fa") "fa" else "fa" }
    }
}
