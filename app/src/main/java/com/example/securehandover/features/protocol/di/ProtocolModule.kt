package com.example.securehandover.features.protocol.di

import com.example.securehandover.features.protocol.data.repository.ProtocolRepositoryImpl
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProtocolModule {

    @Binds
    @Singleton
    abstract fun bindProtocolRepository(
        impl: ProtocolRepositoryImpl
    ): ProtocolRepository
}