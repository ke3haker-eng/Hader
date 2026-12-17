package com.hader.attendance.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldDark = Color(0xFF064E3B)
val EmeraldPrimary = Color(0xFF0F766E)
val EmeraldLight = Color(0xFFCCFBF1)
val SurfaceMint = Color(0xFFF0FDFA)
val SlateText = Color(0xFF0F172A)
val AmberLate = Color(0xFFB45309)

private val HaderLightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldLight,
    onPrimaryContainer = EmeraldDark,
    secondary = EmeraldDark,
    onSecondary = Color.White,
    background = SurfaceMint,
    onBackground = SlateText,
    surface = Color.White,
    onSurface = SlateText
)

@Composable
fun HaderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HaderLightColors,
        content = content
    )
}
