package com.example.fitnesstrackerapp.domain.model

data class Badge(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val isUnlocked: Boolean = false,
    val unlockDateMillis: Long? = null
)
