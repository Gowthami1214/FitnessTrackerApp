package com.example.fitnesstrackerapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fitnesstrackerapp.domain.model.Badge

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val isUnlocked: Boolean,
    val unlockDateMillis: Long?
) {
    fun toDomain(): Badge = Badge(
        id = id,
        title = title,
        description = description,
        iconName = iconName,
        isUnlocked = isUnlocked,
        unlockDateMillis = unlockDateMillis
    )

    companion object {
        fun fromDomain(domain: Badge): BadgeEntity = BadgeEntity(
            id = domain.id,
            title = domain.title,
            description = domain.description,
            iconName = domain.iconName,
            isUnlocked = domain.isUnlocked,
            unlockDateMillis = domain.unlockDateMillis
        )
    }
}
