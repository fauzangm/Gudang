package id.nocturne.offlinefirst.core.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogDao
import id.nocturne.offlinefirst.core.data.local.db.AppDatabase
import id.nocturne.offlinefirst.core.data.local.db.MIGRATION_1_2
import id.nocturne.offlinefirst.core.data.local.error.AppErrorLogDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DbModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppConstant.APP_DB_NAME)
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideChangeLogDao(db: AppDatabase): ChangeLogDao = db.changeLogDao()

    @Provides
    fun provideAppErrorLogDao(db: AppDatabase): AppErrorLogDao = db.appErrorLogDao()
}
