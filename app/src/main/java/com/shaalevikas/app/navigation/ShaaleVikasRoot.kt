package com.shaalevikas.app.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shaalevikas.app.ui.screens.AddNeedScreen
import com.shaalevikas.app.ui.screens.CommunityFeedScreen
import com.shaalevikas.app.ui.screens.HomeDashboardScreen
import com.shaalevikas.app.ui.screens.InsightsScreen
import com.shaalevikas.app.ui.screens.NeedDetailsScreen
import com.shaalevikas.app.ui.screens.NotificationsScreen
import com.shaalevikas.app.ui.screens.OnboardingScreen
import com.shaalevikas.app.ui.screens.ProfileScreen
import com.shaalevikas.app.ui.screens.ProgressTrackingScreen
import com.shaalevikas.app.ui.screens.RoleSelectionScreen
import com.shaalevikas.app.ui.screens.SettingsScreen
import com.shaalevikas.app.ui.screens.SplashScreen

private data class BottomDestination(
    val route: Route,
    val label: String,
    val icon: ImageVector
)

private val bottomDestinations = listOf(
    BottomDestination(Route.Home, "Home", Icons.Rounded.Home),
    BottomDestination(Route.Community, "Community", Icons.Rounded.People),
    BottomDestination(Route.Progress, "Updates", Icons.Rounded.Timeline),
    BottomDestination(Route.Notifications, "Alerts", Icons.Rounded.Notifications),
    BottomDestination(Route.Profile, "Profile", Icons.Rounded.Person)
)

@Composable
fun ShaaleVikasRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomDestinations.any { it.route.value == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    tonalElevation = 8.dp
                ) {
                    bottomDestinations.forEach { destination ->
                        val selected = destination.route.value == currentRoute
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route.value) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Route.Splash.value,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Route.Splash.value) {
                SplashScreen(
                    onFinished = { onboardingComplete ->
                        navController.navigate(if (onboardingComplete) Route.Home.value else Route.RoleSelection.value) {
                            popUpTo(Route.Splash.value) { inclusive = true }
                        }
                    }
                )
            }
            composable(Route.RoleSelection.value) {
                RoleSelectionScreen(
                    onContinue = {
                        navController.navigate(Route.Onboarding.value)
                    }
                )
            }
            composable(Route.Onboarding.value) {
                OnboardingScreen(
                    onComplete = {
                        navController.navigate(Route.Home.value) {
                            popUpTo(Route.RoleSelection.value) { inclusive = true }
                        }
                    }
                )
            }
            composable(Route.Home.value) {
                HomeDashboardScreen(
                    onNeedClick = { navController.navigate(Route.NeedDetails.create(it)) },
                    onAddNeed = { navController.navigate(Route.AddNeed.value) },
                    onInsights = { navController.navigate(Route.Insights.value) },
                    onProgress = { navController.navigate(Route.Progress.value) }
                )
            }
            composable(Route.Community.value) {
                CommunityFeedScreen(
                    onNeedClick = { navController.navigate(Route.NeedDetails.create(it)) }
                )
            }
            composable(Route.Progress.value) {
                ProgressTrackingScreen(
                    onBack = null,
                    onNeedClick = { navController.navigate(Route.NeedDetails.create(it)) }
                )
            }
            composable(Route.Notifications.value) {
                NotificationsScreen()
            }
            composable(Route.Profile.value) {
                ProfileScreen(
                    onSettings = { navController.navigate(Route.Settings.value) }
                )
            }
            composable(Route.NeedDetails.value) {
                NeedDetailsScreen(
                    onBack = { navController.popBackStack() },
                    onViewUpdates = { navController.navigate(Route.Progress.value) }
                )
            }
            composable(Route.AddNeed.value) {
                AddNeedScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(Route.Insights.value) {
                InsightsScreen(onBack = { navController.popBackStack() })
            }
            composable(Route.Settings.value) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onReset = {
                        navController.navigate(Route.RoleSelection.value) {
                            popUpTo(Route.Home.value) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
