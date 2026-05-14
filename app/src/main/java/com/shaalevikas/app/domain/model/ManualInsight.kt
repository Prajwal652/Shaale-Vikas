package com.shaalevikas.app.domain.model

data class ManualInsight(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val actionSteps: List<String>,
    val impactSummary: String,
    val priorityScore: Int
)
