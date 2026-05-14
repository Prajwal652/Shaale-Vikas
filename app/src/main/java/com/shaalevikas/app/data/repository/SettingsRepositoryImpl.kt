package com.shaalevikas.app.data.repository

import com.shaalevikas.app.data.preferences.UserPreferencesDataSource
import com.shaalevikas.app.domain.model.AppSettings
import com.shaalevikas.app.domain.model.UserRole
import com.shaalevikas.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataSource: UserPreferencesDataSource
) : SettingsRepository {
    override val settings: Flow<AppSettings> = dataSource.settings

    override suspend fun setDarkMode(enabled: Boolean) = dataSource.setDarkMode(enabled)

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataSource.setNotificationsEnabled(enabled)
    }

    override suspend fun setLanguage(language: String) = dataSource.setLanguage(language)

    override suspend fun setSelectedRole(role: UserRole) = dataSource.setSelectedRole(role)

    override suspend fun setSelectedSchool(schoolId: String) = dataSource.setSelectedSchool(schoolId)

    override suspend fun setOnboardingComplete(complete: Boolean) {
        dataSource.setOnboardingComplete(complete)
    }

    override suspend fun resetOnboarding() = dataSource.resetOnboarding()
}
