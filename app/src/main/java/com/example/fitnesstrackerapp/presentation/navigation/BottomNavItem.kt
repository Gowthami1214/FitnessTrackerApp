package com.example.fitnesstrackerapp.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home.route, "Dashboard", Icons.Default.Dashboard)
    object History : BottomNavItem(Screen.WorkoutHistory.route, "History", Icons.Default.History)
    object Statistics : BottomNavItem(Screen.Statistics.route, "Stats", Icons.Default.TrendingUp)
    object Goals : BottomNavItem(Screen.Goals.route, "Badges", Icons.Default.EmojiEvents)
    object Profile : BottomNavItem(Screen.Profile.route, "Profile", Icons.Default.Person)
}
