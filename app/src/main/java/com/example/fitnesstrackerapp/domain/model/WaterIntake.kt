package com.example.fitnesstrackerapp.domain.model

data class WaterIntake(
    val id: Long = 0,
    val date: String, // format: "yyyy-MM-dd"
    val amountMl: Int
)
