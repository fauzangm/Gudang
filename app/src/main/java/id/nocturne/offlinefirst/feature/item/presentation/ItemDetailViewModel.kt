package id.nocturne.offlinefirst.feature.item.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.nocturne.offlinefirst.core.constant.ExtraKey
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.usecase.interactor.ItemUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** null = masih memuat, [DetailState.Gone] = item sudah dihapus permanen. */
sealed interface DetailState {
    data class Found(val item: Item) : DetailState
    data object Gone : DetailState
}

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    private val useCase: ItemUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val itemId: String = checkNotNull(savedStateHandle[ExtraKey.ITEM_ID])

    val item: StateFlow<DetailState?> = useCase.observeItem(itemId)
        .map { if (it == null) DetailState.Gone else DetailState.Found(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    val history: StateFlow<List<ChangeLogEntity>> = useCase.observeChangeLog(itemId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    private val _message = Channel<String>(Channel.BUFFERED)
    val message = _message.receiveAsFlow()

    fun archive() {
        viewModelScope.launch {
            when (val result = useCase.archiveItem(itemId)) {
                is Resource.Success -> _message.send("Item dipindahkan ke arsip")
                is Resource.Error -> _message.send(result.message)
                Resource.Loading -> Unit
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}
