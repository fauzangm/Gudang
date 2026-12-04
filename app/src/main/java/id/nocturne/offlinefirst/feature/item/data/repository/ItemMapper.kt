package id.nocturne.offlinefirst.feature.item.data.repository

import id.nocturne.offlinefirst.feature.item.data.local.entity.ItemEntity
import id.nocturne.offlinefirst.feature.item.data.local.entity.ItemWithSyncRow
import id.nocturne.offlinefirst.feature.item.domain.model.Item

fun ItemEntity.toDomain() = Item(
    id = id,
    sku = sku,
    name = name,
    qty = qty,
    unit = unit,
    location = location,
    note = note,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ItemWithSyncRow.toDomain() = item.toDomain().copy(syncStatus = syncState)
