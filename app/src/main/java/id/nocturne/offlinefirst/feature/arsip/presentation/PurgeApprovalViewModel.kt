package id.nocturne.offlinefirst.feature.arsip.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.nocturne.offlinefirst.core.constant.ExtraKey
import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.feature.arsip.data.local.model.PurgeFormState
import id.nocturne.offlinefirst.feature.arsip.domain.usecase.interactor.ArsipUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PurgeApprovalViewModel @Inject constructor(
    private val useCase: ArsipUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val itemId: String = checkNotNull(savedStateHandle[ExtraKey.ITEM_ID])

    val state = PurgeFormState()

    private val _done = Channel<String>(Channel.BUFFERED)
    val done = _done.receiveAsFlow()

    init {
        viewModelScope.launch {
            when (val result = useCase.getItem(itemId)) {
                is Resource.Success -> state.item.value = result.data
                is Resource.Error -> state.errorMessage.value = result.message
                Resource.Loading -> Unit
            }
        }
    }

    fun purge() {
        if (!state.canPurge.value) return
        viewModelScope.launch {
            state.loading.value = true
            state.errorMessage.value = null
            val result = useCase.purgeItem(
                itemId = itemId,
                spvPin = state.pin.value,
                reason = state.reason.value,
            )
            state.loading.value = false
            when (result) {
                is Resource.Success -> _done.send("Item dihapus permanen. Riwayat tetap tersimpan.")
                is Resource.Error -> {
                    state.errorMessage.value = result.message
                    state.pin.value = ""
                }
                Resource.Loading -> Unit
            }
        }
    }
}
