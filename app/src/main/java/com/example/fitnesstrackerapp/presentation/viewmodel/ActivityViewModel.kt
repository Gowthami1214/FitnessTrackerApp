package com.example.fitnesstrackerapp.presentation.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstrackerapp.data.service.TrackingService
import com.example.fitnesstrackerapp.domain.model.ActivitySession
import com.example.fitnesstrackerapp.domain.model.ActivityType
import com.example.fitnesstrackerapp.domain.repository.FitnessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val fitnessRepository: FitnessRepository
) : ViewModel() {

    // Live Service states mapped to ViewModel flows
    val isTracking: StateFlow<Boolean> = TrackingService.isTracking
    val currentActivityType: StateFlow<ActivityType> = TrackingService.currentActivityType
    val activeDurationMillis: StateFlow<Long> = TrackingService.activeDurationMillis
    val sessionSteps: StateFlow<Int> = TrackingService.sessionSteps
    val sessionDistanceKm: StateFlow<Float> = TrackingService.sessionDistanceKm
    val sessionCaloriesBurned: StateFlow<Float> = TrackingService.sessionCaloriesBurned

    // All logged workouts
    val allSessions: StateFlow<List<ActivitySession>> = fitnessRepository.getAllActivitySessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun startSession(context: Context, type: ActivityType) {
        val intent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_START
            putExtra(TrackingService.EXTRA_ACTIVITY_TYPE, type.name)
        }
        context.startService(intent)
    }

    fun pauseSession(context: Context) {
        val intent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_PAUSE
        }
        context.startService(intent)
    }

    fun stopSession(context: Context) {
        val intent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_STOP
        }
        context.startService(intent)
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            fitnessRepository.deleteActivitySession(sessionId)
        }
    }
}
