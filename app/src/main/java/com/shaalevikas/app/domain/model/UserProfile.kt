package com.shaalevikas.app.domain.model

data class UserProfile(
    val id: String,
    val name: String,
    val role: UserRole,
    val schoolId: String,
    val phone: String,
    val village: String,
    val totalPledged: Long,
    val volunteerHours: Int,
    val supportedSchoolIds: List<String>,
    val badges: List<String>
)
