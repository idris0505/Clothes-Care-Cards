package com.example.assignment3.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val shenSePeiSe = darkColorScheme(
    primary = Color(0xFF89D5C6),
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF075044),
    onPrimaryContainer = Color(0xFFABF2E1),
    secondary = Color(0xFFB3CCC5),
    secondaryContainer = Color(0xFF344C45),
    onSecondaryContainer = Color(0xFFCFE8E0),
    background = Color(0xFF101513),
    surface = Color(0xFF101513),
    surfaceContainer = Color(0xFF1C211E),
    surfaceContainerLow = Color(0xFF181D1A),
    surfaceContainerHigh = Color(0xFF262C28),
    tertiary = Color(0xFFB6C8E9)
)

private val qianSePeiSe = lightColorScheme(
    primary = Color(0xFF176B5C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC0ECDD),
    onPrimaryContainer = Color(0xFF074D40),
    secondary = Color(0xFF4D635C),
    secondaryContainer = Color(0xFFD9E9E2),
    onSecondaryContainer = Color(0xFF253F36),
    background = Color(0xFFF7FAF8),
    surface = Color(0xFFF7FAF8),
    surfaceContainer = Color(0xFFECF2EE),
    surfaceContainerLow = Color(0xFFF1F6F2),
    surfaceContainerHigh = Color(0xFFE5EDE7),
    tertiary = Color(0xFF415F83)

)

@Composable
fun Assignment3Theme(
    shenSeMoShi: Boolean = isSystemInDarkTheme(),
    neiRong: @Composable () -> Unit
) {
    val peiSe = if (shenSeMoShi) shenSePeiSe else qianSePeiSe

    MaterialTheme(
        colorScheme = peiSe,
        content = neiRong
    )
}
