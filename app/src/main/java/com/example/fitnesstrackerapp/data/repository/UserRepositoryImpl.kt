package com.example.fitnesstrackerapp.data.repository

import com.example.fitnesstrackerapp.data.preferences.PreferencesManager
import com.example.fitnesstrackerapp.domain.model.UserProfile
import com.example.fitnesstrackerapp.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val preferencesManager: PreferencesManager
) : UserRepository {

    override fun getUserProfile(): Flow<UserProfile> = preferencesManager.userProfileFlow

    override suspend fun saveUserProfile(profile: UserProfile) {
        preferencesManager.saveUserProfile(profile)
    }
}
