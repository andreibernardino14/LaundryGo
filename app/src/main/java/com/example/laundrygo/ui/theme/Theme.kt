package com.example.laundrygo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LaundryGoColorScheme = lightColorScheme(
    primary = Color(0xFF1E88E5),
    onPrimary = Color.White,

    secondary = Color(0xFF42A5F5),
    onSecondary = Color.White,

    background = Color.White,
    onBackground = Color.Black,

    surface = Color.White,
    onSurface = Color.Black,

    primaryContainer = Color(0xFFE3F2FD),
    onPrimaryContainer = Color.Black
)

@Composable
fun LaundryGoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LaundryGoColorScheme,
        typography = Typography,
        content = content
    )
}