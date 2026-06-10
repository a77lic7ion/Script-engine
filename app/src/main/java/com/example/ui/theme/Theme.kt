package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ScriptAccentHi,
    onPrimary = ScriptAccentDarkGroup,
    secondary = ScriptAccent,
    onSecondary = ScriptText,
    background = ScriptBg,
    onBackground = ScriptText,
    surface = ScriptSurface,
    onSurface = ScriptText,
    surfaceVariant = ScriptBorder,
    onSurfaceVariant = ScriptTextDim,
    outline = ScriptBorderLight
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    // We enforce the premium dark theme throughout the app to match the cinema-contemplative "Script Engine"
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
