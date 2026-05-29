package com.example.fitnesstrackerapp.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitnesstrackerapp.domain.model.Badge
import com.example.fitnesstrackerapp.presentation.components.ConfettiCelebration
import com.example.fitnesstrackerapp.presentation.components.GlassCard
import com.example.fitnesstrackerapp.presentation.viewmodel.DashboardViewModel
import com.example.fitnesstrackerapp.ui.theme.*

@Composable
fun GoalsScreen(
    navController: NavController,
    viewModel: DashboardViewModel
) {
    val badges by viewModel.badges.collectAsState()
    val streak by viewModel.streakCount.collectAsState()

    var triggerConfetti by remember { mutableStateOf(false) }

    // Trigger confetti on start if any badge is unlocked or streak > 0
    LaunchedEffect(badges) {
        if (badges.any { it.isUnlocked } || streak > 0) {
            triggerConfetti = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .padding(bottom = 60.dp) // navigation padding
        ) {
            // Header
            Text(
                text = "ACHIEVEMENTS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            )

            // Streak overview card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Daily Fitness Streak",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Complete 8,000 steps daily to keep your streak hot!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (streak > 0) BrightCoral.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = if (streak > 0) BrightCoral else Color.Gray,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "$streak Days",
                            color = if (streak > 0) MaterialTheme.colorScheme.onSurface else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Text(
                text = "Unlockable Milestones",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Badges Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(badges) { badge ->
                    BadgeCard(badge = badge)
                }
            }
        }

        // Overlay Confetti Particle Emitter
        ConfettiCelebration(isTriggered = triggerConfetti, modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun BadgeCard(badge: Badge) {
    val icon = when (badge.iconName) {
        "ic_badge_steps" -> Icons.Default.DirectionsWalk
        "ic_badge_5k" -> Icons.Default.DirectionsRun
        "ic_badge_10k" -> Icons.Default.WorkspacePremium
        "ic_badge_water" -> Icons.Default.LocalDrink
        "ic_badge_streak_3" -> Icons.Default.LocalFireDepartment
        "ic_badge_workout_3" -> Icons.Default.FitnessCenter
        else -> Icons.Default.EmojiEvents
    }

    val glowColor = if (badge.isUnlocked) MaterialTheme.colorScheme.primary else Color.Transparent
    val cardBgColor = if (badge.isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cardBgColor)
            .border(
                width = 1.dp,
                color = if (badge.isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(if (badge.isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                    .border(2.dp, if (badge.isUnlocked) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (badge.isUnlocked) MaterialTheme.colorScheme.primary else Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = badge.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (badge.isUnlocked) MaterialTheme.colorScheme.onSurface else Color.Gray,
                textAlign = TextAlign.Center
            )

            Text(
                text = badge.description,
                fontSize = 10.sp,
                color = if (badge.isUnlocked) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else Color.Gray.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                lineHeight = 12.sp
            )

            if (badge.isUnlocked) {
                Text(
                    text = "UNLOCKED",
                    fontSize = 8.sp,
                    color = NeonGreen,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            } else {
                Text(
                    text = "LOCKED",
                    fontSize = 8.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
