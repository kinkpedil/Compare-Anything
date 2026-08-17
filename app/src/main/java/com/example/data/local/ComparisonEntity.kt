package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comparisons")
data class ComparisonEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val itemsSummary: String, // comma separated items
    val userContext: String?,
    val winner: String,
    val winnerReason: String,
    val resultJson: String, // full ComparisonResult JSON
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
