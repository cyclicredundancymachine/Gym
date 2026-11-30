package com.petegym.companion.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GraphiteColors = darkColorScheme(
    primary = Color(0xFF009DFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF183A64),
    onPrimaryContainer = Color(0xFFD6E4FF),
    background = Color(0xFF0C1219),
    onBackground = Color(0xFFE3E6EE),
    surface = Color(0xFF181F27),
    onSurface = Color(0xFFE3E6EE),
    surfaceVariant = Color(0xFF252B36),
    onSurfaceVariant = Color(0xFFB6BECD),
    outline = Color(0xFF6E7781),
)

@Composable
fun CompanionTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GraphiteColors, shapes = Shapes(
        small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(16.dp)),
        typography = Typography(
            headlineLarge = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
            headlineSmall = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
            titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
            titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
            bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
            bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)),
        content = content)
}
