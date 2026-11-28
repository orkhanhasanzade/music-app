package com.example.mymusicapp.presentation.settings

sealed interface SettingsIntent {
    data class ToggleDarkMode(val enabled: Boolean) : SettingsIntent
    data class SelectLanguage(val languageCode: String) : SettingsIntent
    data class ShowLanguageDialog(val show: Boolean) : SettingsIntent
}

data class SettingsUiState(
    val isDarkMode: Boolean = false,
    val languageCode: String = "en",
    val showLanguageDialog: Boolean = false
)

sealed interface SettingsEffect {
    data class ShowToast(val message: String) : SettingsEffect
}
