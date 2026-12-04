package id.nocturne.offlinefirst.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.nocturne.offlinefirst.core.data.repository.ChangeLogRepositoryImpl
import id.nocturne.offlinefirst.core.domain.repository.ChangeLogRepository
import id.nocturne.offlinefirst.feature.arsip.data.repository.ArsipRepositoryImpl
import id.nocturne.offlinefirst.feature.arsip.domain.repository.ArsipRepository
import id.nocturne.offlinefirst.feature.item.data.repository.ItemRepositoryImpl
import id.nocturne.offlinefirst.feature.item.domain.repository.ItemRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepoModule {

    @Binds
    abstract fun bindChangeLogRepository(impl: ChangeLogRepositoryImpl): ChangeLogRepository

    @Binds
    abstract fun bindItemRepository(impl: ItemRepositoryImpl): ItemRepository

    @Binds
    abstract fun bindArsipRepository(impl: ArsipRepositoryImpl): ArsipRepository
}
