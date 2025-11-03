package com.example.myapplication001.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ThemeViewModel(private val settingsDataStore: SettingsDataStore) : ViewModel() {

    private val _themeState = MutableStateFlow(ThemeState())
    val themeState: StateFlow<ThemeState> = _themeState

    init {
        viewModelScope.launch {
            settingsDataStore.theme.collect { theme ->
                _themeState.value = ThemeState(theme)
            }
        }
    }

    fun onThemeChange(theme: AppTheme) {
        viewModelScope.launch {
            settingsDataStore.saveTheme(theme)
        }
    }
}

data class ThemeState(val theme: AppTheme = AppTheme.SYSTEM)

enum class AppTheme {
    LIGHT, DARK, SYSTEM
}
