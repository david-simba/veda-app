@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.veda.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Paleta de Veda. La app es solo oscura. */
object Fk {
    val Bg = Color(0xFF090D0C)
    val Surface = Color(0xFF121A18)
    val Surface2 = Color(0xFF19221F)
    val Accent = Color(0xFF00D6A0)
    val AccentMuted = Color(0xFF0C8F6B)
    val Text = Color(0xFFF2F5F3)
    val TextSoft = Color(0xFF899590)
    val Border = Color(0xFF1F2B28)
    val Border2 = Color(0xFF2A3834)
    val Danger = Color(0xFFE5776B)
    /** Fondo inferior de las tarjetas (el superior es [Surface]). */
    val PanelBottom = Color(0xFF0D1412)
}

private fun manrope(w: Int) = Font(R.font.manrope, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
val Sans = FontFamily(manrope(400), manrope(500), manrope(600), manrope(700))

private fun t(size: Int, line: Int, weight: Int, spacing: Float = 0f) =
    TextStyle(fontFamily = Sans, fontSize = size.sp, lineHeight = line.sp, fontWeight = FontWeight(weight), letterSpacing = spacing.sp)

private val type = Typography(
    displayLarge = t(80, 84, 700, -2f),
    displayMedium = t(48, 54, 700, -1f),
    headlineMedium = t(28, 34, 700, -0.5f),
    headlineSmall = t(22, 28, 700),
    titleMedium = t(16, 22, 600),
    bodyLarge = t(16, 24, 500),
    bodyMedium = t(14, 20, 400),
    labelLarge = t(14, 20, 600),
    labelSmall = t(12, 16, 500),
)

private val colors = darkColorScheme(
    primary = Fk.Accent, onPrimary = Fk.Bg,
    secondary = Fk.AccentMuted, onSecondary = Fk.Text,
    background = Fk.Bg, onBackground = Fk.Text,
    surface = Fk.Bg, onSurface = Fk.Text,
    surfaceVariant = Fk.Surface2, onSurfaceVariant = Fk.TextSoft,
    surfaceContainer = Fk.Surface, surfaceContainerHigh = Fk.Surface2, surfaceContainerHighest = Fk.Surface2,
    outline = Fk.Border2, outlineVariant = Fk.Border,
)

@Composable
fun VedaTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = colors, typography = type) {
        // Fija fondo y color de texto base para toda la app.
        Surface(Modifier.fillMaxSize(), color = Fk.Bg, contentColor = Fk.Text, content = content)
    }
