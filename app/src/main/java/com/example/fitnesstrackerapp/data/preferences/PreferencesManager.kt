package com.example.fitnesstrackerapp.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.fitnesstrackerapp.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fitness_settings")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_HEIGHT_CM = floatPreferencesKey("height_cm")
        val KEY_WEIGHT_KG = floatPreferencesKey("weight_kg")
        val KEY_AGE = intPreferencesKey("age")
        val KEY_GENDER = stringPreferencesKey("gender")
        val KEY_STEP_GOAL = intPreferencesKey("step_goal")
        val KEY_WATER_GOAL_ML = intPreferencesKey("water_goal_ml")
        val KEY_IS_METRIC = booleanPreferencesKey("is_metric")
        val KEY_ACTIVITY_PREFERENCE = stringPreferencesKey("activity_preference")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_LOGGED_IN = booleanPreferencesKey("logged_in")
    }

    val userProfileFlow: Flow<UserProfile> = dataStore.data.map { preferences ->
        UserProfile(
            username = preferences[KEY_USERNAME] ?: "Fitness Enthusiast",
            heightCm = preferences[KEY_HEIGHT_CM] ?: 170f,
            weightKg = preferences[KEY_WEIGHT_KG] ?: 70f,
            age = preferences[KEY_AGE] ?: 25,
            gender = preferences[KEY_GENDER] ?: "Male",
            stepGoal = preferences[KEY_STEP_GOAL] ?: 8000,
            waterGoalMl = preferences[KEY_WATER_GOAL_ML] ?: 2000,
            isMetric = preferences[KEY_IS_METRIC] ?: true,
            activityPreference = preferences[KEY_ACTIVITY_PREFERENCE] ?: "Walking",
            isOnboardingCompleted = preferences[KEY_ONBOARDING_COMPLETED] ?: false,
            isUserLoggedIn = preferences[KEY_LOGGED_IN] ?: false
        )
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        dataStore.edit { preferences ->
            preferences[KEY_USERNAME] = profile.username
            preferences[KEY_HEIGHT_CM] = profile.heightCm
            preferences[KEY_WEIGHT_KG] = profile.weightKg
            preferences[KEY_AGE] = profile.age
            preferences[KEY_GENDER] = profile.gender
            preferences[KEY_STEP_GOAL] = profile.stepGoal
            preferences[KEY_WATER_GOAL_ML] = profile.waterGoalMl
            preferences[KEY_IS_METRIC] = profile.isMetric
            preferences[KEY_ACTIVITY_PREFERENCE] = profile.activityPreference
            preferences[KEY_ONBOARDING_COMPLETED] = profile.isOnboardingCompleted
            preferences[KEY_LOGGED_IN] = profile.isUserLoggedIn
        }
    }
}
