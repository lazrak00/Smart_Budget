package com.example.smartbudget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Vert = Color(0xFF1F4D3A)
val VertClair = Color(0xFFDCE6DC)
val Creme = Color(0xFFF7F2E8)
val CremeFonce = Color(0xFFEDE4D3)
val Ligne = Color(0xFFD8CDB8)
val Encre = Color(0xFF2B2A27)
val Gris = Color(0xFF7D7668)
val Terre = Color(0xFFB5502F)
val Moutarde = Color(0xFFD29B38)

val couleursGraphique = listOf(
    Vert,
    Terre,
    Moutarde,
    Color(0xFF6E9277),
    Color(0xFF8C6A4F),
    Color(0xFF4F6D7A),
    Color(0xFFA9798F),
    Color(0xFFBFAE8E),
    Color(0xFF555049)
)

private val couleurs = lightColorScheme(
    primary = Vert,
    onPrimary = Creme,
    primaryContainer = VertClair,
    onPrimaryContainer = Vert,
    secondary = Terre,
    onSecondary = Creme,
    background = Creme,
    onBackground = Encre,
    surface = Creme,
    onSurface = Encre,
    surfaceVariant = CremeFonce,
    onSurfaceVariant = Gris,
    outline = Ligne,
    error = Terre,
    surfaceContainerLowest = Creme,
    surfaceContainerLow = Creme,
    surfaceContainer = Creme,
    surfaceContainerHigh = Creme,
    surfaceContainerHighest = CremeFonce
)

private val typographie = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp
    )
)

@Composable
fun SmartBudgetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = couleurs,
        typography = typographie,
        content = content
    )
}
