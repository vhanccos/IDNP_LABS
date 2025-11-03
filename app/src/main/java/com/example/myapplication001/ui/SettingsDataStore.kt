package com.example.myapplication001.ui

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsDataStore(private val context: Context) {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
    private val themeKey = stringPreferencesKey("theme")

    val theme: Flow<AppTheme> = context.dataStore.data.map {
        val themeName = it[themeKey] ?: AppTheme.SYSTEM.name
        AppTheme.valueOf(themeName)
    }

    suspend fun saveTheme(theme: AppTheme) {
        context.dataStore.edit {
            it[themeKey] = theme.name
        }
    }
}
