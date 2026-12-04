package com.harun.splitledger.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

object SplitLedgerTheme {
    val semanticColors: SplitLedgerSemanticColors
        @Composable get() = LocalSplitLedgerColors.current
}

val LocalSplitLedgerColors = staticCompositionLocalOf { LightSemanticColors }

@Composable
fun SplitLedgerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SplitLedgerDarkColorScheme else SplitLedgerLightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSplitLedgerColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SplitLedgerTypography,
            content = content,
        )
    }
}