package com.salarycalc.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF1F5FBF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7FA),
    onPrimaryContainer = Color(0xFF0B2A5C),
    secondary = Color(0xFF4A6491),
    secondaryContainer = Color(0xFFDCE7FA),
    onSecondaryContainer = Color(0xFF0B2A5C),
    background = Color(0xFFFAFBFD),
    surface = Color(0xFFFAFBFD),
    onSurface = Color(0xFF1A1C20),
    surfaceVariant = Color(0xFFE1E6EF),
    surfaceContainer = Color(0xFFEEF1F7),
    surfaceContainerHigh = Color(0xFFE8ECF3),
    surfaceContainerHighest = Color(0xFFE2E7EF),
    outline = Color(0xFF747B88),
    outlineVariant = Color(0xFFC4CAD5),
    error = Color(0xFFC62828),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF9DBDF5),
    onPrimary = Color(0xFF0B2A5C),
    primaryContainer = Color(0xFF1C3C70),
    onPrimaryContainer = Color(0xFFDCE7FA),
    secondaryContainer = Color(0xFF2A3F63),
    onSecondaryContainer = Color(0xFFDCE7FA),
)

@Composable
fun SalaryTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
