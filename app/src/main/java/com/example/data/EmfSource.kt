package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "emf_sources")
data class EmfSource(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val category: SourceCategory,
    val name: String,
    val distanceMeters: Double,
    val usageState: UsageState,
    val durationHours: Double,
    val barrier: String,
    val confidence: String
)
