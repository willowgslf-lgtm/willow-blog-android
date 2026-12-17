package io.github.willowgslf.myblog.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1769E0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8F1FF),
    onPrimaryContainer = Color(0xFF0B3D91),
    secondary = Color(0xFF56616F),
    background = Color(0xFFF6F8FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFEEF2F6),
    onBackground = Color(0xFF17202A),
    onSurface = Color(0xFF17202A),
    outline = Color(0xFFDCE2E9),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FB8FF),
    onPrimary = Color(0xFF062B66),
    primaryContainer = Color(0xFF173A70),
    onPrimaryContainer = Color(0xFFDCE9FF),
    secondary = Color(0xFF9AA8B7),
    background = Color(0xFF0B0F14),
    surface = Color(0xFF11171F),
    surfaceVariant = Color(0xFF161E28),
    onBackground = Color(0xFFE6EDF3),
    onSurface = Color(0xFFE6EDF3),
    outline = Color(0xFF222D39),
)

@Composable
fun BlogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
