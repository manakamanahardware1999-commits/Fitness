package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    primaryContainer = TealContainerDark,
    secondary = SlateSecondaryDark,
    tertiary = AmberAccentDark,
    background = CharcoalBackground,
    surface = SoftGreySurface,
    onPrimary = CharcoalBackground,
    onSecondary = CharcoalBackground,
    onTertiary = CharcoalBackground,
    onBackground = MintOnBackgroundDark,
    onSurface = MintOnBackgroundDark
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    primaryContainer = TealContainer,
    secondary = SlateSecondary,
    tertiary = AmberAccent,
    background = SlateBackground,
    surface = PureWhite,
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onTertiary = PureWhite,
    onBackground = SlateOnBackground,
    onSurface = SlateOnBackground
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
