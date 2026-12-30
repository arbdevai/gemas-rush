package com.arbdevai.gemasrush.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Cream = Color(0xFFFFF7E8)
val Ink = Color(0xFF3A2430)
val Pink = Color(0xFFFF6FA5)
val Gold = Color(0xFFFFC53D)
val CyanPop = Color(0xFF19B8C9)
val Danger = Color(0xFFB3122E)

private val scheme = lightColorScheme(
    primary = Pink,
    onPrimary = Color.White,
    secondary = CyanPop,
    tertiary = Gold,
    background = Cream,
    surface = Color.White,
    onBackground = Ink,
    onSurface = Ink,
    error = Danger
)

private val typography = Typography(
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 17.sp, fontWeight = FontWeight.Bold),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 24.sp, fontWeight = FontWeight.Black)
)

@Composable
fun GemasTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}
