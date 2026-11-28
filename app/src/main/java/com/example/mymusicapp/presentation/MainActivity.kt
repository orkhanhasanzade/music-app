package com.example.mymusicapp.presentation

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.mymusicapp.data.settings.SettingsManager
import com.example.mymusicapp.presentation.ui.theme.MyMusicAppTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsManager: SettingsManager

    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val langCode = prefs.getString("key_language", "en") ?: "en"
        val locale = Locale.forLanguageTag(langCode)
        Locale.setDefault(locale)

        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        val localizedContext = newBase.createConfigurationContext(config)
        super.attachBaseContext(localizedContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by settingsManager.isDarkMode.collectAsState()
            val languageCode by settingsManager.languageCode.collectAsState()

            val currentContext = LocalContext.current
            LaunchedEffect(languageCode) {
                val currentLang = currentContext.resources.configuration.locales[0].language
                if (currentLang != languageCode) {
                    recreate()
                }
            }

            MyMusicAppTheme(darkTheme = isDarkMode) {
                MainScreen()
            }
        }
    }
}
