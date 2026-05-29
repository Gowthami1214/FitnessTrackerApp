package com.example.fitnesstrackerapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstrackerapp.domain.model.Badge
import com.example.fitnesstrackerapp.domain.model.DailyActivity
import com.example.fitnesstrackerapp.domain.model.SleepRecord
import com.example.fitnesstrackerapp.domain.model.UserProfile
import com.example.fitnesstrackerapp.domain.repository.FitnessRepository
import com.example.fitnesstrackerapp.domain.repository.UserRepository
import com.example.fitnesstrackerapp.domain.repository.WaterRepository
import com.example.fitnesstrackerapp.domain.repository.SleepRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val fitnessRepository: FitnessRepository,
    private val userRepository: UserRepository,
    private val waterRepository: WaterRepository,
    private val sleepRepository: SleepRepository
) : ViewModel() {

    private val todayDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE)

    val userProfile: StateFlow<UserProfile> = userRepository.getUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val todayActivity: StateFlow<DailyActivity> = fitnessRepository.getDailyActivityForDate(todayDate)
        .map { it ?: DailyActivity(todayDate, 0, 0f, 0f, 0) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyActivity(todayDate, 0, 0f, 0f, 0)
        )

    val todayWaterIntake: StateFlow<Int> = waterRepository.getTotalWaterIntakeForDate(todayDate)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val todaySleepRecord: StateFlow<SleepRecord?> = sleepRepository.getSleepRecordForDate(todayDate)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val recentSessions = fitnessRepository.getAllActivitySessions()
        .map { list -> list.take(3) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val weeklyActivityHistory = fitnessRepository.getDailyActivityHistory()
        .map { list -> list.take(7).reversed() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val badges: StateFlow<List<Badge>> = fitnessRepository.getBadges()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val streakCount: StateFlow<Int> = fitnessRepository.getStreakCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val motivationalQuote = flow {
        val quotes = listOf(
            "Every step is a step closer to your goals.",
            "Consistency is the key to unlocking your potential.",
            "Your body can stand almost anything. It's your mind that you have to convince.",
            "Success is what you do repeatedly.",
            "Hydration is fuel for your cells. Keep drinking!",
            "Small progress is still progress. Keep going!",
            "Make today count. Tomorrow is a clean slate."
        )
        emit(quotes.random())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Unlock your potential today."
    )

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            waterRepository.addWaterIntake(todayDate, amountMl)
        }
    }

    fun mockSingleStep() {
        viewModelScope.launch {
            val profile = userProfile.value
            fitnessRepository.addStepsToDate(todayDate, 100, profile.heightCm, profile.weightKg)
        }
    }

    fun mockSleepLogs() {
        viewModelScope.launch {
            val record = SleepRecord(
                date = todayDate,
                durationHours = 7.5f,
                deepSleepMinutes = 120,
                lightSleepMinutes = 330,
                sleepQuality = "Good"
            )
            sleepRepository.insertSleepRecord(record)
        }
    }
}
