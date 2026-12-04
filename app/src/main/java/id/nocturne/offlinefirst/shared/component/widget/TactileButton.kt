package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import id.nocturne.offlinefirst.shared.thema.BrandGold
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.shared.thema.OutlineWarm
import id.nocturne.offlinefirst.shared.thema.ShadowWarm
import id.nocturne.offlinefirst.shared.thema.SurfaceWhite
import id.nocturne.offlinefirst.shared.thema.SyncRejected
import id.nocturne.offlinefirst.shared.thema.SyncRejectedDark
import id.nocturne.offlinefirst.shared.thema.TextSecondary
import id.nocturne.offlinefirst.utils.Dimens

enum class TactileVariant { Primary, Danger }

/**
 * Tombol "Warm Tactile" (FLOW.md §11): gradient emas → coklat, garis kilau di atas, bayangan bawah.
 * Saat ditekan tombol "turun": skala mengecil dan bayangan menipis.
 */
@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    variant: TactileVariant = TactileVariant.Primary,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val active = enabled && !loading
    val scale by animateFloatAsState(if (pressed) Dimens.pressedScale else 1f, label = "scale")
    val elevation by animateDpAsState(
        targetValue = when {
            !active -> Dimens.hairline
            pressed -> Dimens.buttonElevationPressed
            else -> Dimens.buttonElevation
        },
        label = "elevation",
    )
    val shape = RoundedCornerShape(Dimens.bigRadius)
    val brush = when {
        !active -> Brush.verticalGradient(listOf(OutlineWarm, OutlineWarm))
        variant == TactileVariant.Danger -> Brush.verticalGradient(listOf(SyncRejected, SyncRejectedDark))
        else -> Brush.verticalGradient(listOf(BrandGold, BrandPrimary, BrandPrimaryDark))
    }
    val contentColor = if (active) SurfaceWhite else TextSecondary

    Box(
        modifier = modifier
            .heightIn(min = Dimens.buttonHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(elevation, shape, ambientColor = ShadowWarm, spotColor = ShadowWarm)
            .clip(shape)
            .background(brush)
            .tactileHighlight(active)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = SurfaceWhite),
                enabled = active,
                onClick = onClick,
            )
            .padding(horizontal = Dimens.defaultPadding, vertical = Dimens.smallPadding),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dimens.iconDefault),
                color = BrandPrimary,
                strokeWidth = Dimens.thickStroke,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(Dimens.iconDefault))
                    Spacer(Modifier.width(Dimens.smallMargin))
                }
                Text(text = text, color = contentColor, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Garis kilau tipis di bagian atas permukaan, memberi kesan timbul. */
fun Modifier.tactileHighlight(enabled: Boolean = true): Modifier = drawWithContent {
    drawContent()
    if (enabled) {
        val inset = size.height * 0.18f
        drawLine(
            color = Color.White.copy(alpha = 0.45f),
            start = Offset(inset, Dimens.highlightStroke.toPx()),
            end = Offset(size.width - inset, Dimens.highlightStroke.toPx()),
            strokeWidth = Dimens.highlightStroke.toPx(),
        )
    }
}

/** Tombol sekunder: putih dengan border coklat emas, tetap mengikuti tinggi tombol tactile. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = BrandPrimary,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(Dimens.bigRadius)
    Box(
        modifier = modifier
            .heightIn(min = Dimens.buttonHeight)
            .clip(shape)
            .background(SurfaceWhite)
            .border(Dimens.thickStroke, contentColor.copy(alpha = if (enabled) 1f else Dimens.dimmedAlpha), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = Dimens.mediumPadding, vertical = Dimens.smallPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(Dimens.iconDefault))
                Spacer(Modifier.width(Dimens.smallMargin))
            }
            Text(text = text, color = contentColor, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}
