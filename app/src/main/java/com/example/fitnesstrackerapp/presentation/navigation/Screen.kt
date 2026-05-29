package com.example.fitnesstrackerapp.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Home : Screen("home")
    object ActivityTracking : Screen("activity_tracking")
    object Statistics : Screen("statistics")
    object Goals : Screen("goals")
    object WorkoutHistory : Screen("workout_history")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
}
