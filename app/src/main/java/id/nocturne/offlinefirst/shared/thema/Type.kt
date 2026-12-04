package id.nocturne.offlinefirst.shared.thema

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import id.nocturne.offlinefirst.R

val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_bold, FontWeight.Bold),
)

/** Untuk SKU, request/approval code, hash, seq. */
val MonoFamily = FontFamily.Monospace

private val Default = Typography()

private fun TextStyle.geist(): TextStyle = copy(fontFamily = Geist)

val AppTypography = Typography(
    displayLarge = Default.displayLarge.geist(),
    displayMedium = Default.displayMedium.geist(),
    displaySmall = Default.displaySmall.geist(),
    headlineLarge = Default.headlineLarge.geist(),
    headlineMedium = Default.headlineMedium.geist(),
    headlineSmall = Default.headlineSmall.geist(),
    titleLarge = Default.titleLarge.geist().copy(fontWeight = FontWeight.Bold),
    titleMedium = Default.titleMedium.geist().copy(fontWeight = FontWeight.SemiBold),
    titleSmall = Default.titleSmall.geist().copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = Default.bodyLarge.geist(),
    bodyMedium = Default.bodyMedium.geist(),
    bodySmall = Default.bodySmall.geist(),
    labelLarge = Default.labelLarge.geist().copy(fontWeight = FontWeight.SemiBold),
    labelMedium = Default.labelMedium.geist(),
    labelSmall = Default.labelSmall.geist(),
)
