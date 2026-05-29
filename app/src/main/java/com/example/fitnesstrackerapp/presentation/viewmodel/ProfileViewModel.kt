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
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = userRepository.getUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val editUsername = MutableStateFlow("")
    val editHeight = MutableStateFlow("")
    val editWeight = MutableStateFlow("")
    val editAge = MutableStateFlow("")
    val editGender = MutableStateFlow("")
    val editStepGoal = MutableStateFlow("")
    val editWaterGoal = MutableStateFlow("")

    fun initEditFields(profile: UserProfile) {
        editUsername.value = profile.username
        editHeight.value = profile.heightCm.toString()
        editWeight.value = profile.weightKg.toString()
        editAge.value = profile.age.toString()
        editGender.value = profile.gender
        editStepGoal.value = profile.stepGoal.toString()
        editWaterGoal.value = profile.waterGoalMl.toString()
    }

    fun saveProfileChanges() {
        viewModelScope.launch {
            val current = userProfile.value
            val updated = current.copy(
                username = editUsername.value.ifEmpty { current.username },
                heightCm = editHeight.value.toFloatOrNull() ?: current.heightCm,
                weightKg = editWeight.value.toFloatOrNull() ?: current.weightKg,
                age = editAge.value.toIntOrNull() ?: current.age,
                gender = editGender.value,
                stepGoal = editStepGoal.value.toIntOrNull() ?: current.stepGoal,
                waterGoalMl = editWaterGoal.value.toIntOrNull() ?: current.waterGoalMl
            )
            userRepository.saveUserProfile(updated)
        }
    }
}
