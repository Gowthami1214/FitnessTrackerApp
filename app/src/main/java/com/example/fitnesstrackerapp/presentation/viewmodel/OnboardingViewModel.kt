package com.example.fitnesstrackerapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstrackerapp.domain.model.UserProfile
import com.example.fitnesstrackerapp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = userRepository.getUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val username = MutableStateFlow("")
    val age = MutableStateFlow("25")
    val height = MutableStateFlow("170")
    val weight = MutableStateFlow("70")
    val gender = MutableStateFlow("Male")
    val stepGoal = MutableStateFlow("10000")
    val waterGoal = MutableStateFlow("2500")

    fun completeOnboarding(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val profile = UserProfile(
                username = username.value.ifEmpty { "Fitness Enthusiast" },
                age = age.value.toIntOrNull() ?: 25,
                heightCm = height.value.toFloatOrNull() ?: 170f,
                weightKg = weight.value.toFloatOrNull() ?: 70f,
                gender = gender.value,
                stepGoal = stepGoal.value.toIntOrNull() ?: 10000,
                waterGoalMl = waterGoal.value.toIntOrNull() ?: 2500,
                isOnboardingCompleted = true,
                isUserLoggedIn = true
            )
            userRepository.saveUserProfile(profile)
            onSuccess()
        }
    }
}
