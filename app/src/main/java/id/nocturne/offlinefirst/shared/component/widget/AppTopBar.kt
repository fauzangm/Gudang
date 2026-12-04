package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.shared.thema.OutlineWarm
import id.nocturne.offlinefirst.shared.thema.SurfaceWhite
import id.nocturne.offlinefirst.shared.thema.TextSecondary
import id.nocturne.offlinefirst.utils.Dimens

/** Top bar putih dengan judul coklat emas (FLOW.md §11). */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    background: Color = SurfaceWhite,
    titleColor: Color = BrandPrimary,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Column(modifier = modifier.background(background).statusBarsPadding()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.topBarHeight)
                .padding(horizontal = Dimens.xsPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = titleColor)
                }
            } else {
                Spacer(Modifier.width(Dimens.mediumMargin))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                }
            }
            actions()
        }
        HorizontalDivider(color = OutlineWarm, thickness = Dimens.hairline)
    }
}
