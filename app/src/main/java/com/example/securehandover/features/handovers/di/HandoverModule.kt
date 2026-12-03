package com.example.securehandover.features.handovers.di

import com.example.securehandover.features.handovers.data.repository.HandoverRepositoryImpl
import com.example.securehandover.features.handovers.domain.repository.HandoverRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HandoverModule {

    @Binds
    @Singleton
    abstract fun bindHandoverRepository(
        impl: HandoverRepositoryImpl
    ): HandoverRepository
}