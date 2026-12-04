package id.nocturne.offlinefirst.feature.arsip.data.local.model

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.feature.item.domain.model.Item

@Stable
class PurgeFormState {
    val item = mutableStateOf<Item?>(null)
    val reason = mutableStateOf("")
    val pin = mutableStateOf("")
    val loading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)

    val canPurge = derivedStateOf {
        reason.value.isNotBlank() && pin.value.length == AppConstant.SPV_PIN_LENGTH && !loading.value
    }
}
