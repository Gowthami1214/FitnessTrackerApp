package com.example.fitnesstrackerapp.domain.model

data class UserProfile(
    val heightCm: Float = 170f,
    val weightKg: Float = 70f,
    val age: Int = 25,
    val gender: String = "Male",
    val stepGoal: Int = 10000,
    val waterGoalMl: Int = 2500,
    val isMetric: Boolean = true, // true: km/kg, false: miles/lbs
    val activityPreference: String = "Walking",
    val isOnboardingCompleted: Boolean = false,
    val isUserLoggedIn: Boolean = false,
    val username: String = "User"
) {
    val bmi: Float
        get() {
            val heightM = heightCm / 100f
            return if (heightM > 0) weightKg / (heightM * heightM) else 0f
        }

    val bmiCategory: String
        get() {
            val score = bmi
            return when {
                score < 18.5 -> "Underweight"
                score < 25.0 -> "Normal"
                score < 30.0 -> "Overweight"
                else -> "Obese"
            }
        }
}
