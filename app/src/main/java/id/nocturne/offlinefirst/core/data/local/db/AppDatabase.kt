package id.nocturne.offlinefirst.core.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogDao
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.data.local.error.AppErrorLogDao
import id.nocturne.offlinefirst.core.data.local.error.AppErrorLogEntity
import id.nocturne.offlinefirst.feature.item.data.local.entity.ItemDao
import id.nocturne.offlinefirst.feature.item.data.local.entity.ItemEntity

@Database(
    entities = [
        ItemEntity::class,
        ChangeLogEntity::class,
        AppErrorLogEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
    abstract fun changeLogDao(): ChangeLogDao
    abstract fun appErrorLogDao(): AppErrorLogDao
}

/** v2: tabel approval_request dihapus karena PURGE memakai PIN SPV statis (FLOW.md D7). */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS approval_request")
    }
}
