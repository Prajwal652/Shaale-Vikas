package com.shaalevikas.app.domain.model

data class AppSettings(
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val language: String = "English",
    val onboardingComplete: Boolean = false,
    val selectedRole: UserRole = UserRole.SUPPORTER,
    val selectedSchoolId: String = "school_hulikere"
)
