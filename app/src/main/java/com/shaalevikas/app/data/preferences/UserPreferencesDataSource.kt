package com.shaalevikas.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shaalevikas.app.domain.model.AppSettings
import com.shaalevikas.app.domain.model.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

private val Context.shaaleVikasDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shaale_vikas_settings"
)

class UserPreferencesDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val darkMode = booleanPreferencesKey("dark_mode")
        val notifications = booleanPreferencesKey("notifications_enabled")
        val language = stringPreferencesKey("language")
        val onboarding = booleanPreferencesKey("onboarding_complete")
        val role = stringPreferencesKey("selected_role")
        val school = stringPreferencesKey("selected_school")
    }

    val settings: Flow<AppSettings> = context.shaaleVikasDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw exception
        }
        .map { preferences ->
            AppSettings(
                darkMode = preferences[Keys.darkMode] ?: false,
                notificationsEnabled = preferences[Keys.notifications] ?: true,
                language = preferences[Keys.language] ?: "English",
                onboardingComplete = preferences[Keys.onboarding] ?: false,
                selectedRole = preferences[Keys.role].toRole(),
                selectedSchoolId = preferences[Keys.school] ?: "school_hulikere"
            )
        }

    suspend fun setDarkMode(enabled: Boolean) {
        context.shaaleVikasDataStore.edit { it[Keys.darkMode] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.shaaleVikasDataStore.edit { it[Keys.notifications] = enabled }
    }

    suspend fun setLanguage(language: String) {
        context.shaaleVikasDataStore.edit { it[Keys.language] = language }
    }

    suspend fun setSelectedRole(role: UserRole) {
        context.shaaleVikasDataStore.edit { it[Keys.role] = role.name }
    }

    suspend fun setSelectedSchool(schoolId: String) {
        context.shaaleVikasDataStore.edit { it[Keys.school] = schoolId }
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.shaaleVikasDataStore.edit { it[Keys.onboarding] = complete }
    }

    suspend fun resetOnboarding() {
        context.shaaleVikasDataStore.edit {
            it[Keys.onboarding] = false
            it[Keys.role] = UserRole.SUPPORTER.name
            it[Keys.school] = "school_hulikere"
        }
    }

    private fun String?.toRole(): UserRole {
        return runCatching { UserRole.valueOf(this ?: UserRole.SUPPORTER.name) }
            .getOrDefault(UserRole.SUPPORTER)
    }
}
