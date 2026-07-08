package com.example.careerconnect.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    background = BackgroundOffWhite,
    onBackground = TextDarkGray,
    surface = Color.White,
    onSurface = TextDarkGray,
    error = ErrorRed,
    secondary = PrimaryBlue.copy(alpha = 0.7f),
    outline = LightGray
)

@Composable
fun CareerconnectTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
