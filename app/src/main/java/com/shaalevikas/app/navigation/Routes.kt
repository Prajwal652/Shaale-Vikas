package com.shaalevikas.app.navigation

sealed class Route(val value: String) {
    data object Splash : Route("splash")
    data object RoleSelection : Route("role-selection")
    data object Onboarding : Route("onboarding")
    data object Home : Route("home")
    data object Community : Route("community")
    data object Progress : Route("progress")
    data object Notifications : Route("notifications")
    data object Profile : Route("profile")
    data object NeedDetails : Route("need/{needId}") {
        fun create(needId: String) = "need/$needId"
    }
    data object AddNeed : Route("add-need")
    data object Insights : Route("insights")
    data object Settings : Route("settings")
}
