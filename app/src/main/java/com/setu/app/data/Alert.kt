package com.setu.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AlertStatus { ACTIVE, RESOLVED, CANCELLED }

@Entity(tableName = "alerts")
data class Alert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val raisedAtMillis: Long,
    val raisedByName: String,
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val audioFilePath: String?,
    val status: String = AlertStatus.ACTIVE.name,
    val notifiedVolunteerCount: Int = 0,
    val notifiedCircleCount: Int = 0,
)
