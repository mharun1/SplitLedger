package com.harun.splitledger

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.harun.splitledger.domain.model.AppThemeMode
import com.harun.splitledger.domain.model.UserPreferences
import com.harun.splitledger.domain.repository.UserPreferencesRepository
import com.harun.splitledger.ui.navigation.SplitLedgerNavHost
import com.harun.splitledger.ui.theme.SplitLedgerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository
    private val defaultLightScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
    private val defaultDarkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencesFlow = userPreferencesRepository.observeUserPreferences()

        setContent {
            val preferences = preferencesFlow.collectAsStateWithLifecycle(UserPreferences())
            val isDark = when (preferences.value.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT
                    ) { isDark },
                    navigationBarStyle = SystemBarStyle.auto(
                        lightScrim = defaultLightScrim,
                        darkScrim = defaultDarkScrim
                    ) { isDark }
                )
                onDispose { }
            }

            SplitLedgerTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SharedTransitionLayout {
                        SplitLedgerNavHost(this, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}