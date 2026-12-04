package id.nocturne.offlinefirst.core.data.local.changelog

enum class ChangeAction { CREATE, UPDATE, ARCHIVE, RESTORE, PURGE }

enum class EntityType { ITEM }

/** REJECTED = sudah sampai server tapi ditandai tidak valid (FLOW.md D13). */
enum class SyncStatus { PENDING, IN_FLIGHT, SYNCED, REJECTED }
