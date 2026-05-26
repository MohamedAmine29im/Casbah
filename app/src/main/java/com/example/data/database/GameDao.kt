package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    fun getAllProgressFlow(): Flow<List<LevelProgress>>

    @Query("SELECT * FROM level_progress WHERE levelId = :levelId LIMIT 1")
    suspend fun getLevelProgress(levelId: Int): LevelProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLevelProgress(progress: LevelProgress)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInitialLevels(levels: List<LevelProgress>)

    @Query("UPDATE level_progress SET isCompleted = 0, bestTimeSeconds = 0, score = 0, hintsUsed = 0, puzzleStateJson = ''")
    suspend fun resetAllProgress()

    @Query("UPDATE level_progress SET isUnlocked = 1 WHERE levelId = :levelId")
    suspend fun unlockLevel(levelId: Int)
}
