package com.shaalevikas.app.di

import com.shaalevikas.app.data.repository.FixedManualInsightsRepository
import com.shaalevikas.app.data.repository.LocalCommunityRepository
import com.shaalevikas.app.data.repository.SettingsRepositoryImpl
import com.shaalevikas.app.domain.repository.CommunityRepository
import com.shaalevikas.app.domain.repository.ManualInsightsRepository
import com.shaalevikas.app.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindCommunityRepository(repository: LocalCommunityRepository): CommunityRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(repository: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindManualInsightsRepository(repository: FixedManualInsightsRepository): ManualInsightsRepository
}
