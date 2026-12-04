package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import id.nocturne.offlinefirst.shared.thema.BrandGoldSoft
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.shared.thema.MonoFamily
import id.nocturne.offlinefirst.shared.thema.OutlineWarm
import id.nocturne.offlinefirst.utils.Dimens

private val codeStyle = TextStyle(
    fontFamily = MonoFamily,
    fontWeight = FontWeight.Bold,
    fontSize = Dimens.codeText,
    color = BrandPrimaryDark,
)

/** Kotak per digit, sedikit "tenggelam" seperti keypad brankas (FLOW.md §11). */
@Composable
private fun CodeBox(char: Char?, focused: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(Dimens.defaultRadius)
    Box(
        modifier = modifier
            .height(Dimens.codeBoxHeight)
            .background(BrandGoldSoft, shape)
            .border(
                width = if (focused) Dimens.thickStroke else Dimens.defaultStroke,
                color = if (focused) BrandPrimary else OutlineWarm,
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = char?.toString() ?: "", style = codeStyle)
    }
}

/**
 * Input kode/PIN berbentuk kotak per digit. Lebar kotak menyesuaikan layar
 * (maksimal [Dimens.codeBoxWidth]) supaya tidak terpotong di HP kecil.
 */
@Composable
fun CodeInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    keyboardType: KeyboardType = KeyboardType.NumberPassword,
) {
    BasicTextField(
        value = value,
        onValueChange = { input ->
            val clean = input.uppercase().filter { it.isLetterOrDigit() }.take(length)
            onValueChange(clean)
        },
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.xsMargin, Alignment.CenterHorizontally),
            ) {
                repeat(length) { index ->
                    CodeBox(
                        char = value.getOrNull(index),
                        focused = index == value.length,
                        modifier = Modifier.weight(1f).widthIn(max = Dimens.codeBoxWidth),
                    )
                }
            }
        },
    )
}
