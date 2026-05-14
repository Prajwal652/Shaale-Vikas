package com.shaalevikas.app.domain.model

data class ProgressUpdate(
    val id: String,
    val needId: String,
    val schoolId: String,
    val title: String,
    val description: String,
    val timestamp: Long,
    val imageUrl: String?,
    val milestonePercent: Int
)
