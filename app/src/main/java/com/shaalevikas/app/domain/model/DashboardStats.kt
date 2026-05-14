package com.shaalevikas.app.domain.model

data class DashboardStats(
    val activeNeeds: Int,
    val completedNeeds: Int,
    val totalEstimated: Long,
    val totalCollected: Long,
    val pledgeCount: Int,
    val volunteerHours: Int,
    val studentsImpacted: Int
) {
    val progress: Float
        get() = if (totalEstimated <= 0L) 0f else (totalCollected.toFloat() / totalEstimated).coerceIn(0f, 1f)
}
