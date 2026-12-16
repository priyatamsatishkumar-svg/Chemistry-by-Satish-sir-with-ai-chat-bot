package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.LanguageMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "satish_sir_prefs")

class UserPreferencesRepository(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val languageModeKey = stringPreferencesKey("language_mode")

    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[darkModeKey] ?: false
    }

    val languageMode: Flow<LanguageMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[languageModeKey]
        if (raw == LanguageMode.HINGLISH_DEVANAGARI.name) {
            LanguageMode.HINGLISH_DEVANAGARI
        } else {
            LanguageMode.ENGLISH
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }

    suspend fun setLanguageMode(mode: LanguageMode) {
        context.dataStore.edit { prefs ->
            prefs[languageModeKey] = mode.name
        }
    }
}
