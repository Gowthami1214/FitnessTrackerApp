package com.example.fitnesstrackerapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstrackerapp.domain.model.UserProfile
import com.example.fitnesstrackerapp.domain.repository.UserRepository
import com.example.fitnesstrackerapp.domain.repository.FitnessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val fitnessRepository: FitnessRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = userRepository.getUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    fun toggleUnitPreference() {
        viewModelScope.launch {
            val current = userProfile.value
            val updated = current.copy(isMetric = !current.isMetric)
            userRepository.saveUserProfile(updated)
        }
    }

    fun updateActivityPreference(pref: String) {
        viewModelScope.launch {
            val current = userProfile.value
            val updated = current.copy(activityPreference = pref)
            userRepository.saveUserProfile(updated)
        }
    }

    fun exportFitnessReport(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val history = fitnessRepository.getDailyActivityHistory().first()
            val sessions = fitnessRepository.getAllActivitySessions().first()
            val profile = userProfile.value

            val totalSteps = history.sumOf { it.steps }
            val totalDistance = history.sumOf { it.distanceKm.toDouble() }
            val totalCalories = history.sumOf { it.caloriesBurned.toDouble() }
            
            val report = """
                FITNESS SUMMARY REPORT - ${profile.username}
                ------------------------------------------
                Unit System: ${if (profile.isMetric) "Metric (km, kg)" else "Imperial (miles, lbs)"}
                Total Steps Logged: $totalSteps steps
                Total Distance Cover: %.2f km
                Total Calories Burned: %.0f kcal
                Total Tracked Sessions: ${sessions.size}
                Streak Count: Active
                ------------------------------------------
                Thank you for using Fitness Tracker!
            """.trimIndent().format(totalDistance, totalCalories)

            onResult(report)
        }
    }
}
