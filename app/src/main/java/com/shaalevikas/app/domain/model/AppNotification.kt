package com.shaalevikas.app.domain.model

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val type: NotificationType,
    val read: Boolean
)

enum class NotificationType(val label: String) {
    NEW_NEED("New Need"),
    MILESTONE("Milestone"),
    COMPLETED("Completed"),
    UPDATE("Update")
}
