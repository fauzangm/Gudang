package id.nocturne.offlinefirst.feature.item.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.nocturne.offlinefirst.core.domain.model.SyncStatusInfo
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.usecase.interactor.ItemUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ItemListViewModel @Inject constructor(
    private val useCase: ItemUseCase,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val items: StateFlow<List<Item>?> = _query
        .flatMapLatest { useCase.observeItemList(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    val syncStatus: StateFlow<SyncStatusInfo> = useCase.observeSyncStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), SyncStatusInfo())

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun syncNow() = useCase.syncNow()

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}
