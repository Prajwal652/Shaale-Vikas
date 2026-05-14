package com.shaalevikas.app.domain.model

enum class UserRole(val label: String, val description: String) {
    HEADMASTER(
        label = "Admin / Headmaster",
        description = "Create needs, update progress, and guide community action."
    ),
    SUPPORTER(
        label = "Alumni / Supporter",
        description = "Pledge support, volunteer time, and follow school progress."
    )
}
