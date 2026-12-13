package com.example.smartbudget.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Vert = Color(0xFF245C46)
val VertClair = Color(0xFFE8F0EB)
val Fond = Color(0xFFF6F7F6)
val TexteFonce = Color(0xFF202923)
val Gris = Color(0xFF6F7972)

private val couleurs = lightColorScheme(
    primary = Vert,
    onPrimary = Color.White,
    secondary = Color(0xFF6D8D7B),
    onSecondary = Color.White,
    background = Fond,
    onBackground = TexteFonce,
    surface = Color.White,
    onSurface = TexteFonce,
    surfaceVariant = VertClair,
    onSurfaceVariant = Gris,
    error = Color(0xFFB44848)
)

@Composable
fun SmartBudgetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = couleurs,
        content = content
    )
}
