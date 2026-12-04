package id.nocturne.offlinefirst.shared.thema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = BrandGoldSoft,
    onPrimaryContainer = BrandPrimaryDark,
    secondary = BrandGold,
    onSecondary = TextPrimary,
    secondaryContainer = BrandGoldSoft,
    onSecondaryContainer = BrandPrimaryDark,
    background = BackgroundWarm,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = BrandGoldSoft,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceWhite,
    surfaceContainerLow = BackgroundWarm,
    surfaceContainerHigh = SurfaceWhite,
    outline = OutlineWarm,
    outlineVariant = OutlineWarm,
    error = SyncRejected,
    onError = SurfaceWhite,
)

/** Light mode saja, mengikuti warna brand (FLOW.md D12). */
@Composable
fun GudangTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightScheme,
        typography = AppTypography,
        content = content,
    )
}
