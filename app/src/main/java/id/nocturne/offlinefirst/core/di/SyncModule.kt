package id.nocturne.offlinefirst.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.nocturne.offlinefirst.core.data.local.changelog.EventSigner
import id.nocturne.offlinefirst.core.data.local.changelog.KeystoreEventSigner
import id.nocturne.offlinefirst.core.data.remote.SyncApi
import id.nocturne.offlinefirst.fakeserver.FakeSyncApi

@Module
@InstallIn(SingletonComponent::class)
abstract class SyncModule {

    /** Ganti ke implementasi Retrofit saat backend asli siap (FLOW.md D1). */
    @Binds
    abstract fun bindSyncApi(impl: FakeSyncApi): SyncApi

    @Binds
    abstract fun bindEventSigner(impl: KeystoreEventSigner): EventSigner
}
