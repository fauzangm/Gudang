package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import id.nocturne.offlinefirst.shared.thema.OutlineWarm
import id.nocturne.offlinefirst.shared.thema.ShadowWarm
import id.nocturne.offlinefirst.shared.thema.SurfaceWhite
import id.nocturne.offlinefirst.utils.Dimens

/**
 * Kartu putih dengan bayangan lembut bernuansa coklat + border tipis (kontras tetap aman).
 * Isi tidak pernah diredupkan (FLOW.md D16).
 */
@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    background: Color = SurfaceWhite,
    borderColor: Color = OutlineWarm,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val elevation by animateDpAsState(
        if (pressed) Dimens.cardElevationPressed else Dimens.cardElevation,
        label = "cardElevation",
    )
    val shape = RoundedCornerShape(Dimens.cardRadius)
    Column(
        modifier = modifier
            .shadow(elevation, shape, ambientColor = ShadowWarm.copy(alpha = Dimens.shadowAlpha), spotColor = ShadowWarm.copy(alpha = Dimens.shadowAlpha))
            .clip(shape)
            .background(background)
            .border(Dimens.hairline, borderColor, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(Dimens.defaultPadding),
        content = content,
    )
}
