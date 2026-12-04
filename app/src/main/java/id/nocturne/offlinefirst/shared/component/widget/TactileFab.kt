package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import id.nocturne.offlinefirst.shared.thema.BrandGold
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.shared.thema.ShadowWarm
import id.nocturne.offlinefirst.shared.thema.SurfaceWhite
import id.nocturne.offlinefirst.utils.Dimens

@Composable
fun TactileFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) Dimens.pressedScale else 1f, label = "fabScale")
    val elevation by animateDpAsState(
        if (pressed) Dimens.buttonElevationPressed else Dimens.heroElevation,
        label = "fabElevation",
    )
    Box(
        modifier = modifier
            .size(Dimens.fabSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation, CircleShape, ambientColor = ShadowWarm, spotColor = ShadowWarm)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(BrandGold, BrandPrimary, BrandPrimaryDark)))
            .tactileHighlight()
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = SurfaceWhite),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = SurfaceWhite, modifier = Modifier.size(Dimens.iconDefault))
    }
}
