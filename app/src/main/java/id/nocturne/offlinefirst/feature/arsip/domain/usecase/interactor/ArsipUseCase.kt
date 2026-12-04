package id.nocturne.offlinefirst.feature.arsip.domain.usecase.interactor

import id.nocturne.offlinefirst.feature.arsip.domain.usecase.ObserveArsipListUseCase
import id.nocturne.offlinefirst.feature.arsip.domain.usecase.PurgeItemUseCase
import id.nocturne.offlinefirst.feature.arsip.domain.usecase.RestoreItemUseCase
import id.nocturne.offlinefirst.feature.item.domain.usecase.GetItemUseCase
import javax.inject.Inject

class ArsipUseCase @Inject constructor(
    val observeArsipList: ObserveArsipListUseCase,
    val restoreItem: RestoreItemUseCase,
    val purgeItem: PurgeItemUseCase,
    val getItem: GetItemUseCase,
)
