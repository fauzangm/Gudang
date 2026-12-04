package id.nocturne.offlinefirst.feature.item.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.nocturne.offlinefirst.core.constant.ExtraKey
import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.feature.item.data.local.model.ItemFormState
import id.nocturne.offlinefirst.feature.item.domain.usecase.interactor.ItemUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemFormViewModel @Inject constructor(
    private val useCase: ItemUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val itemId: String? = savedStateHandle[ExtraKey.ITEM_ID]

    val state = ItemFormState()

    private val _saved = Channel<String>(Channel.BUFFERED)
    /** Emit pesan sukses lalu Activity ditutup. */
    val saved = _saved.receiveAsFlow()

    init {
        if (itemId != null) {
            viewModelScope.launch {
                state.loading.value = true
                when (val result = useCase.getItem(itemId)) {
                    is Resource.Success -> state.fill(result.data)
                    is Resource.Error -> state.errorMessage.value = result.message
                    Resource.Loading -> Unit
                }
                state.loading.value = false
            }
        }
    }

    fun save() {
        state.showErrors.value = true
        if (!state.isValid.value || state.loading.value) return
        viewModelScope.launch {
            state.loading.value = true
            state.errorMessage.value = null
            val input = state.toInput()
            val result = if (itemId == null) useCase.createItem(input) else useCase.updateItem(itemId, input)
            state.loading.value = false
            when (result) {
                is Resource.Success -> _saved.send(if (itemId == null) "Item tersimpan" else "Perubahan tersimpan")
                is Resource.Error -> state.errorMessage.value = result.message
                Resource.Loading -> Unit
            }
        }
    }
}
