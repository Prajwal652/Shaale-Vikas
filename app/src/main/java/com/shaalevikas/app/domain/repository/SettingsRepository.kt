package com.shaalevikas.app.domain.repository

import com.shaalevikas.app.domain.model.AppSettings
import com.shaalevikas.app.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setDarkMode(enabled: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setLanguage(language: String)
    suspend fun setSelectedRole(role: UserRole)
    suspend fun setSelectedSchool(schoolId: String)
    suspend fun setOnboardingComplete(complete: Boolean)
    suspend fun resetOnboarding()
}
