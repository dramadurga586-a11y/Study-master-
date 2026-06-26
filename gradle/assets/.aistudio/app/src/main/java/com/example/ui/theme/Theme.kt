package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PureWhiteText,
    onPrimary = BlackBackground,
    secondary = MutedSlateText,
    onSecondary = PureWhiteText,
    background = BlackBackground,
    onBackground = PureWhiteText,
    surface = CharcoalSurface,
    onSurface = PureWhiteText,
    outline = MediumGrayBorder,
    error = CrimsonError
)

private val LightColorScheme = lightColorScheme(
    primary = DeepObsidianText,
    onPrimary = LightBackground,
    secondary = LightSlateText,
    onSecondary = DeepObsidianText,
    background = LightBackground,
    onBackground = DeepObsidianText,
    surface = MutedLightSurface,
    onSurface = DeepObsidianText,
    outline = SoftGrayBorder,
    error = CrimsonError
)

@Composable
fun StudyMasterTheme(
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
