package com.hader.attendance.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldDark = Color(0xFF064E3B)
val EmeraldPrimary = Color(0xFF0F766E)
val EmeraldLight = Color(0xFFCCFBF1)
val EmeraldSoft = Color(0xFFE6FFFA)
val SurfaceMint = Color(0xFFF4FBF9)
val SlateText = Color(0xFF0F172A)
val SlateMuted = Color(0xFF64748B)
val AmberLate = Color(0xFFB45309)
val DangerRed = Color(0xFFDC2626)

private val HaderLightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldLight,
    onPrimaryContainer = EmeraldDark,
    secondary = EmeraldDark,
    onSecondary = Color.White,
    secondaryContainer = EmeraldLight,
    onSecondaryContainer = EmeraldDark,
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    background = SurfaceMint,
    onBackground = SlateText,
    surface = Color.White,
    onSurface = SlateText,
    surfaceVariant = Color(0xFFE6F4F1),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFCBD5E1),
    error = DangerRed,
    onError = Color.White
)

@Composable
fun HaderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HaderLightColors,
        content = content
    )
}
