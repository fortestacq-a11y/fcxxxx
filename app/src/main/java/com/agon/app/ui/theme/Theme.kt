package com.agon.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CalcColorScheme = darkColorScheme(
    primary = AccentOrange,
    secondary = AccentBlue,
    tertiary = AccentGreen,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

@Composable
fun AgonAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CalcColorScheme, content = content)
}
