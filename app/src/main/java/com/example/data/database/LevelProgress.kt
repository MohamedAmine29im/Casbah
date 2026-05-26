package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgress(
    @PrimaryKey val levelId: Int,
    val nameAr: String,
    val nameEn: String,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val bestTimeSeconds: Long = 0L,
    val score: Int = 0,
    val hintsUsed: Int = 0,
    val puzzleStateJson: String = ""
)
