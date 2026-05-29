package com.example.fitnesstrackerapp.data.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.fitnesstrackerapp.MainActivity
import com.example.fitnesstrackerapp.domain.model.ActivitySession
import com.example.fitnesstrackerapp.domain.model.ActivityType
import com.example.fitnesstrackerapp.domain.repository.FitnessRepository
import com.example.fitnesstrackerapp.domain.repository.UserRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@AndroidEntryPoint
class TrackingService : Service(), SensorEventListener {

    @Inject
    lateinit var fitnessRepository: FitnessRepository

    @Inject
    lateinit var userRepository: UserRepository

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private var sensorManager: SensorManager? = null
    private var stepCounterSensor: Sensor? = null
    
    // Initial values for step counter delta
    private var startSteps = -1

    // Notification properties
    private val channelId = "fitness_tracker_tracking_channel"
    private val notificationId = 888

    private var timerJob: Job? = null
    private var mockStepJob: Job? = null

    companion object {
        // Live state available for Compose screens
        val isTracking = MutableStateFlow(false)
        val currentActivityType = MutableStateFlow(ActivityType.WALKING)
        val activeDurationMillis = MutableStateFlow(0L)
        val sessionSteps = MutableStateFlow(0)
        val sessionDistanceKm = MutableStateFlow(0.0f)
        val sessionCaloriesBurned = MutableStateFlow(0.0f)

        // Actions
        const val ACTION_START = "ACTION_START"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_ACTIVITY_TYPE = "EXTRA_ACTIVITY_TYPE"
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepCounterSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            when (it.action) {
                ACTION_START -> {
                    val typeStr = it.getStringExtra(EXTRA_ACTIVITY_TYPE) ?: ActivityType.WALKING.name
                    val activityType = ActivityType.valueOf(typeStr)
                    startTracking(activityType)
                }
                ACTION_PAUSE -> pauseTracking()
                ACTION_STOP -> stopTracking()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTracking(type: ActivityType) {
        if (isTracking.value) return

        isTracking.value = true
        currentActivityType.value = type
        startForeground(notificationId, createNotification("00:00:00", 0, 0f))

        // Reset step counter reference
        startSteps = -1

        // Register hardware sensor
        stepCounterSensor?.let { sensor ->
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        } ?: run {
            // Start simulated steps if sensor not available
            startSimulatedSteps()
        }

        // Start timer
        startTimer()
    }

    private fun pauseTracking() {
        if (!isTracking.value) return
        isTracking.value = false
        // Unregister sensor
        sensorManager?.unregisterListener(this)
        mockStepJob?.cancel()
        timerJob?.cancel()
        
        // Update notification
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, createNotification(formatDuration(activeDurationMillis.value), sessionSteps.value, sessionDistanceKm.value))
    }

    private fun startSimulatedSteps() {
        mockStepJob?.cancel()
        mockStepJob = serviceScope.launch {
            val userProfile = userRepository.getUserProfile().first()
            val stepLengthKm = (userProfile.heightCm * 0.415f) / 100000f
            val weightKg = userProfile.weightKg

            while (isTracking.value) {
                delay(1500) // 1.5 seconds per step simulation
                val newSteps = sessionSteps.value + 1
                sessionSteps.value = newSteps
                sessionDistanceKm.value = newSteps * stepLengthKm
                sessionCaloriesBurned.value = newSteps * (weightKg * 0.00055f)

                // Update notification
                updateNotification()
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        val startTime = System.currentTimeMillis() - activeDurationMillis.value
        timerJob = serviceScope.launch {
            while (isTracking.value) {
                delay(250)
                activeDurationMillis.value = System.currentTimeMillis() - startTime
                updateNotification()
            }
        }
    }

    private fun updateNotification() {
        val formattedTime = formatDuration(activeDurationMillis.value)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, createNotification(formattedTime, sessionSteps.value, sessionDistanceKm.value))
    }

    private fun stopTracking() {
        // Save session data to DB
        val steps = sessionSteps.value
        val distance = sessionDistanceKm.value
        val calories = sessionCaloriesBurned.value
        val duration = activeDurationMillis.value
        val type = currentActivityType.value
        val startTime = System.currentTimeMillis() - duration
        val endTime = System.currentTimeMillis()

        serviceScope.launch {
            if (duration > 1000) { // Only save sessions > 1 second
                val avgSpeed = if (duration > 0) (distance / (duration / 3600000f)) else 0f
                val session = ActivitySession(
                    type = type,
                    startTimeMillis = startTime,
                    endTimeMillis = endTime,
                    durationMillis = duration,
                    distanceKm = distance,
                    caloriesBurned = calories,
                    averageSpeedKmph = avgSpeed,
                    steps = steps
                )
                fitnessRepository.insertActivitySession(session)
            }

            // Reset values
            withContext(Dispatchers.Main) {
                isTracking.value = false
                activeDurationMillis.value = 0L
                sessionSteps.value = 0
                sessionDistanceKm.value = 0f
                sessionCaloriesBurned.value = 0f
            }
            
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }

        sensorManager?.unregisterListener(this)
        mockStepJob?.cancel()
        timerJob?.cancel()
    }

    // SensorEventListener
    override fun onSensorChanged(event: SensorEvent?) {
        if (!isTracking.value) return
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalSteps = event.values[0].toInt()
            if (startSteps < 0) {
                startSteps = totalSteps
            }
            
            val stepsTaken = totalSteps - startSteps
            sessionSteps.value = stepsTaken

            serviceScope.launch {
                val userProfile = userRepository.getUserProfile().first()
                val stepLengthKm = (userProfile.heightCm * 0.415f) / 100000f
                sessionDistanceKm.value = stepsTaken * stepLengthKm
                sessionCaloriesBurned.value = stepsTaken * (userProfile.weightKg * 0.00055f)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    // Helper functions
    private fun createNotification(timeStr: String, steps: Int, distance: Float): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Active Workout Tracker")
            .setContentText("Workout: ${currentActivityType.value.name} | Steps: $steps | Dist: %.2f km".format(distance))
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                channelId, "Workout Active Tracking", NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }

    private fun formatDuration(millis: Long): String {
        val totalSeconds = millis / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = totalSeconds / 3600
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
}
