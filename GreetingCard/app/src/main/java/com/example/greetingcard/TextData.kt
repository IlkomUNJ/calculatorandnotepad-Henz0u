package com.example.greetingcard

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "text_editor_prefs")

class TextEditorDataStore(private val context: Context) {

    companion object {
        val TEXT_KEY = stringPreferencesKey("saved_text")
        val STYLES_KEY = stringPreferencesKey("saved_styles")
    }

    suspend fun saveText(text: String) {
        context.dataStore.edit { preferences ->
            preferences[TEXT_KEY] = text
        }
    }

    suspend fun saveStyles(styles: String) {
        context.dataStore.edit { preferences ->
            preferences[STYLES_KEY] = styles
        }
    }

    val textFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[TEXT_KEY] ?: ""
    }

    val stylesFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[STYLES_KEY] ?: ""
    }
}
