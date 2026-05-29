package com.example.fitnesstrackerapp.presentation.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitnesstrackerapp.domain.model.ActivityType
import com.example.fitnesstrackerapp.presentation.components.GlassCard
import com.example.fitnesstrackerapp.presentation.viewmodel.ActivityViewModel
import com.example.fitnesstrackerapp.ui.theme.*

@Composable
fun ActivityTrackingScreen(
    navController: NavController,
    viewModel: ActivityViewModel
) {
    val context = LocalContext.current

    val isTracking by viewModel.isTracking.collectAsState()
    val activeType by viewModel.currentActivityType.collectAsState()
    val durationMillis by viewModel.activeDurationMillis.collectAsState()
    val liveSteps by viewModel.sessionSteps.collectAsState()
    val liveDistance by viewModel.sessionDistanceKm.collectAsState()
    val liveCalories by viewModel.sessionCaloriesBurned.collectAsState()

    var selectedType by remember { mutableStateOf(ActivityType.WALKING) }

    // Runtime Permission Handling
    val permissionsToRequest = mutableListOf<String>().apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            add(Manifest.permission.ACTIVITY_RECOGNITION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val allGranted = permissions.values.all { it }
            if (allGranted || permissions.isEmpty()) {
                viewModel.startSession(context, selectedType)
            }
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "WORKOUT SESSION",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp)
            )

            // Timer display or Workout selector
            if (isTracking || durationMillis > 0) {
                // Active session dashboard
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = activeType.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreen
                    )
                    Text(
                        text = formatDuration(durationMillis),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LiveStatBox(
                            title = "Live Steps",
                            value = "$liveSteps",
                            icon = Icons.Default.DirectionsWalk,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        LiveStatBox(
                            title = "Distance",
                            value = "%.2f km".format(liveDistance),
                            icon = Icons.Default.Map,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        LiveStatBox(
                            title = "Kcal Burned",
                            value = "%.0f kcal".format(liveCalories),
                            icon = Icons.Default.LocalFireDepartment,
                            color = BrightCoral,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                // Selector view
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Text(
                        text = "Choose Workout Type",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WorkoutSelectorCard(
                            type = ActivityType.WALKING,
                            icon = Icons.Default.DirectionsWalk,
                            isSelected = selectedType == ActivityType.WALKING,
                            onClick = { selectedType = ActivityType.WALKING },
                            modifier = Modifier.weight(1f)
                        )
                        WorkoutSelectorCard(
                            type = ActivityType.RUNNING,
                            icon = Icons.Default.DirectionsRun,
                            isSelected = selectedType == ActivityType.RUNNING,
                            onClick = { selectedType = ActivityType.RUNNING },
                            modifier = Modifier.weight(1f)
                        )
                        WorkoutSelectorCard(
                            type = ActivityType.CYCLING,
                            icon = Icons.Default.DirectionsBike,
                            isSelected = selectedType == ActivityType.CYCLING,
                            onClick = { selectedType = ActivityType.CYCLING },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Cycling uses a GPS speed tracker prototype to track duration and distance.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // Controls Block
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 80.dp) // navigation padding
            ) {
                if (isTracking) {
                    // Pause Button
                    ControlIconButton(
                        icon = Icons.Default.Pause,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        background = MaterialTheme.colorScheme.primary,
                        onClick = { viewModel.pauseSession(context) }
                    )
                } else if (durationMillis > 0) {
                    // Paused: Show Resume & Stop Controls
                    ControlIconButton(
                        icon = Icons.Default.PlayArrow,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        background = NeonGreen,
                        onClick = { viewModel.startSession(context, activeType) }
                    )

                    ControlIconButton(
                        icon = Color.White,
                        tint = Color.White,
                        background = BrightCoral,
                        onClick = { viewModel.stopSession(context) }
                    )
                } else {
                    // Start Button
                    Button(
                        onClick = {
                            if (permissionsToRequest.isNotEmpty()) {
                                permissionLauncher.launch(permissionsToRequest.toTypedArray())
                            } else {
                                viewModel.startSession(context, selectedType)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 40.dp, vertical = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            Text("START WORKOUT", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutSelectorCard(
    type: ActivityType,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unselectedColor = MaterialTheme.colorScheme.surfaceVariant
    val selectedColor = MaterialTheme.colorScheme.primary
    val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) selectedColor else unselectedColor)
            .clickable { onClick() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = type.name,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun LiveStatBox(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 12.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(title, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 10.sp)
        }
    }
}

@Composable
fun ControlIconButton(
    icon: ImageVector,
    tint: Color,
    background: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(background)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(36.dp)
        )
    }
}

@Composable
fun ControlIconButton(
    icon: Color, // dummy signature resolver
    tint: Color,
    background: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(background)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Stop,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(36.dp)
        )
    }
}

private fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    val seconds = totalSeconds % 60
    val minutes = (totalSeconds / 60) % 60
    val hours = totalSeconds / 3600
    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}
