package id.nocturne.offlinefirst.feature.item.domain.usecase.interactor

import id.nocturne.offlinefirst.core.domain.usecase.ObserveChangeLogUseCase
import id.nocturne.offlinefirst.core.domain.usecase.ObserveSyncStatusUseCase
import id.nocturne.offlinefirst.core.domain.usecase.SyncNowUseCase
import id.nocturne.offlinefirst.feature.item.domain.usecase.ArchiveItemUseCase
import id.nocturne.offlinefirst.feature.item.domain.usecase.CreateItemUseCase
import id.nocturne.offlinefirst.feature.item.domain.usecase.GetItemUseCase
import id.nocturne.offlinefirst.feature.item.domain.usecase.ObserveItemListUseCase
import id.nocturne.offlinefirst.feature.item.domain.usecase.ObserveItemUseCase
import id.nocturne.offlinefirst.feature.item.domain.usecase.UpdateItemUseCase
import javax.inject.Inject

class ItemUseCase @Inject constructor(
    val observeItemList: ObserveItemListUseCase,
    val observeItem: ObserveItemUseCase,
    val getItem: GetItemUseCase,
    val createItem: CreateItemUseCase,
    val updateItem: UpdateItemUseCase,
    val archiveItem: ArchiveItemUseCase,
    val observeChangeLog: ObserveChangeLogUseCase,
    val observeSyncStatus: ObserveSyncStatusUseCase,
    val syncNow: SyncNowUseCase,
)
