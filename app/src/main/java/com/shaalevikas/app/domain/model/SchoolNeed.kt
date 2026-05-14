package com.shaalevikas.app.domain.model

data class SchoolNeed(
    val id: String,
    val schoolId: String,
    val title: String,
    val description: String,
    val category: NeedCategory,
    val estimatedCost: Long,
    val collectedAmount: Long,
    val priority: PriorityLevel,
    val beforeImage: String?,
    val afterImage: String?,
    val createdBy: String,
    val timestamp: Long,
    val status: NeedStatus
) {
    val progress: Float
        get() = if (estimatedCost <= 0L) 0f else (collectedAmount.toFloat() / estimatedCost).coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progress * 100).toInt()

    val remainingAmount: Long
        get() = (estimatedCost - collectedAmount).coerceAtLeast(0L)
}
