package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import id.nocturne.offlinefirst.shared.thema.BrandGold
import id.nocturne.offlinefirst.shared.thema.BrandGoldLight
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.shared.thema.ShadowWarm
import id.nocturne.offlinefirst.shared.thema.SurfaceWhite
import id.nocturne.offlinefirst.shared.thema.TextPrimary
import id.nocturne.offlinefirst.shared.thema.TextSecondary
import id.nocturne.offlinefirst.utils.Dimens

/**
 * Placeholder ilustrasi 3D (FLOW.md §11): lingkaran gradient radial + bayangan + icon putih.
 * Diganti aset ilustrasi perusahaan nanti.
 */
@Composable
fun HeroIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(BrandGoldLight, BrandGold, BrandPrimaryDark),
) {
    Box(
        modifier = modifier
            .size(Dimens.heroCircle)
            .shadow(Dimens.heroElevation, CircleShape, ambientColor = ShadowWarm, spotColor = ShadowWarm)
            .background(Brush.radialGradient(colors), CircleShape)
            .tactileHighlight(),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(Dimens.iconHero))
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.bigPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        HeroIcon(icon)
        Spacer(Modifier.height(Dimens.bigMargin))
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Dimens.xsMargin))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
    }
}
