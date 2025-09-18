package com.example.samudrarakshakv1.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class Report(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hazardType: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long
)
