package com.example.fitnesstrackerapp.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitnesstrackerapp.presentation.components.AnimatedBarChart
import com.example.fitnesstrackerapp.presentation.components.AnimatedLineChart
import com.example.fitnesstrackerapp.presentation.components.GlassCard
import com.example.fitnesstrackerapp.presentation.viewmodel.DashboardViewModel
import com.example.fitnesstrackerapp.ui.theme.*

@Composable
fun StatisticsScreen(
    navController: NavController,
    viewModel: DashboardViewModel
) {
    val history by viewModel.weeklyActivityHistory.collectAsState()

    var isWeeklySelected by remember { mutableStateOf(true) }
    val scrollState = rememberScrollState()

    // Generate Weekly/Monthly data list
    val stepData = remember(history, isWeeklySelected) {
        if (isWeeklySelected) {
            history.map { it.steps.toFloat() }
        } else {
            // Generate monthly mock data (30 items)
            List(30) { index -> (6000 + (index * 150) % 7000).toFloat() }
        }
    }

    val calorieData = remember(history, isWeeklySelected) {
        if (isWeeklySelected) {
            history.map { it.caloriesBurned }
        } else {
            // Generate monthly mock data
            List(30) { index -> (300 + (index * 12) % 450).toFloat() }
        }
    }

    val chartLabels = remember(history, isWeeklySelected) {
        if (isWeeklySelected) {
            history.map { it.date.takeLast(2) }
        } else {
            // 30 days labels: select every 5th day label
            List(30) { index -> if (index % 5 == 0) "Day ${index + 1}" else "" }
        }
    }

    val averageSteps = if (stepData.isNotEmpty()) stepData.average().toInt() else 0
    val totalSteps = stepData.sum().toInt()
    val maxSteps = if (stepData.isNotEmpty()) stepData.maxOrNull()?.toInt() ?: 0 else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp) // navigation padding
        ) {
            // Header
            Text(
                text = "ANALYTICS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp)
            )

            // Weekly vs Monthly Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isWeeklySelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { isWeeklySelected = true }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Weekly Report",
                        color = if (isWeeklySelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isWeeklySelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { isWeeklySelected = false }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Monthly Report",
                        color = if (!isWeeklySelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Stats Cards Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 12.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Average Steps", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text("$averageSteps", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 12.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Max Steps", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text("$maxSteps", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = NeonGreen)
                    }
                }
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 12.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total steps", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text("$totalSteps", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Step Trend Chart (Line Chart)
            Text(
                text = "Steps Progression Trend",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp)
            )

            AnimatedLineChart(
                data = stepData,
                labels = chartLabels,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 24.dp)
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp)),
                lineColor = MaterialTheme.colorScheme.primary,
                fillColors = listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), Color.Transparent)
            )

            // Calorie Trend Chart (Bar Chart)
            Text(
                text = "Calories Burned (kcal) Summary",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp)
            )

            AnimatedBarChart(
                data = calorieData,
                labels = chartLabels,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 24.dp)
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp)),
                barColors = listOf(BrightCoral, NeonOrange)
            )
        }
    }
}
