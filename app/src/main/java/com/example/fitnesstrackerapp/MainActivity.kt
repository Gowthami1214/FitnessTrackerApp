package com.example.fitnesstrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fitnesstrackerapp.presentation.navigation.BottomNavItem
import com.example.fitnesstrackerapp.presentation.navigation.Screen
import com.example.fitnesstrackerapp.presentation.screens.*
import com.example.fitnesstrackerapp.presentation.viewmodel.*
import com.example.fitnesstrackerapp.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FItnessTrackerAppTheme {
                FitnessAppContent()
            }
        }
    }
}

@Composable
fun FitnessAppContent() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Define bottom nav routes
    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.History,
        BottomNavItem.Statistics,
        BottomNavItem.Goals,
        BottomNavItem.Profile
    )

    // Determine bottom bar visibility
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // Retrieve ViewModel instances scoped to Hilt
        val onboardingViewModel: OnboardingViewModel = hiltViewModel()
        val dashboardViewModel: DashboardViewModel = hiltViewModel()
        val activityViewModel: ActivityViewModel = hiltViewModel()
        val profileViewModel: ProfileViewModel = hiltViewModel()
        val settingsViewModel: SettingsViewModel = hiltViewModel()

        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(navController, onboardingViewModel)
            }
            
            composable(Screen.Onboarding.route) {
                OnboardingScreen(navController, onboardingViewModel)
            }
            
            composable(Screen.Login.route) {
                LoginSignupScreen(navController)
            }
            
            composable(Screen.Home.route) {
                HomeDashboardScreen(navController, dashboardViewModel)
            }
            
            composable(Screen.WorkoutHistory.route) {
                WorkoutHistoryScreen(navController, activityViewModel)
            }
            
            composable(Screen.Statistics.route) {
                StatisticsScreen(navController, dashboardViewModel)
            }
            
            composable(Screen.Goals.route) {
                GoalsScreen(navController, dashboardViewModel)
            }
            
            composable(Screen.Profile.route) {
                ProfileScreen(navController, profileViewModel)
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen(navController, settingsViewModel)
            }
        }
    }
}