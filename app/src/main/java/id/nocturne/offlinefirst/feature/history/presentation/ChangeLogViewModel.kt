package id.nocturne.offlinefirst.feature.history.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.data.local.changelog.SyncStatus
import id.nocturne.offlinefirst.core.domain.model.SyncStatusInfo
import id.nocturne.offlinefirst.core.domain.usecase.ObserveChangeLogUseCase
import id.nocturne.offlinefirst.core.domain.usecase.ObserveSyncStatusUseCase
import id.nocturne.offlinefirst.core.domain.usecase.SyncNowUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class LogFilter(val label: String) { ALL("Semua"), PENDING("Menunggu"), SYNCED("Tersinkron"), REJECTED("Ditolak") }

@HiltViewModel
class ChangeLogViewModel @Inject constructor(
    observeChangeLog: ObserveChangeLogUseCase,
    observeSyncStatus: ObserveSyncStatusUseCase,
    private val syncNowUseCase: SyncNowUseCase,
) : ViewModel() {

    private val _filter = MutableStateFlow(LogFilter.ALL)
    val filter: StateFlow<LogFilter> = _filter.asStateFlow()

    val logs: StateFlow<List<ChangeLogEntity>> = combine(observeChangeLog(), _filter) { logs, filter ->
        when (filter) {
            LogFilter.ALL -> logs
            LogFilter.PENDING -> logs.filter { it.syncStatus == SyncStatus.PENDING || it.syncStatus == SyncStatus.IN_FLIGHT }
            LogFilter.SYNCED -> logs.filter { it.syncStatus == SyncStatus.SYNCED }
            LogFilter.REJECTED -> logs.filter { it.syncStatus == SyncStatus.REJECTED }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val syncStatus: StateFlow<SyncStatusInfo> = observeSyncStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), SyncStatusInfo())

    fun onFilterChange(value: LogFilter) {
        _filter.value = value
    }

    fun syncNow() = syncNowUseCase()

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}
