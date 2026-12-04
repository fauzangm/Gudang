package id.nocturne.offlinefirst.feature.arsip.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.feature.arsip.domain.usecase.interactor.ArsipUseCase
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ArsipListViewModel @Inject constructor(
    private val useCase: ArsipUseCase,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val items: StateFlow<List<Item>?> = _query
        .flatMapLatest { useCase.observeArsipList(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    private val _message = Channel<String>(Channel.BUFFERED)
    val message = _message.receiveAsFlow()

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun restore(item: Item) {
        viewModelScope.launch {
            when (val result = useCase.restoreItem(item.id)) {
                is Resource.Success -> _message.send("${item.name} dipulihkan")
                is Resource.Error -> _message.send(result.message)
                Resource.Loading -> Unit
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}
