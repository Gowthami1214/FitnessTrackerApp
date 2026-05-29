package com.example.fitnesstrackerapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fitnesstrackerapp.domain.model.WaterIntake

@Entity(tableName = "water_intakes")
data class WaterIntakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // "yyyy-MM-dd"
    val amountMl: Int
) {
    fun toDomain(): WaterIntake = WaterIntake(
        id = id,
        date = date,
        amountMl = amountMl
    )

    companion object {
        fun fromDomain(domain: WaterIntake): WaterIntakeEntity = WaterIntakeEntity(
            id = domain.id,
            date = domain.date,
            amountMl = domain.amountMl
        )
    }
}
