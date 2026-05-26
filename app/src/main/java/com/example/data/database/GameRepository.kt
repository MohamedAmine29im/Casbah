package com.example.data.database

import kotlinx.coroutines.flow.Flow

class GameRepository(private val gameDao: GameDao) {

    val allProgress: Flow<List<LevelProgress>> = gameDao.getAllProgressFlow()

    suspend fun getLevelProgress(levelId: Int): LevelProgress? {
        return gameDao.getLevelProgress(levelId)
    }

    suspend fun saveLevelProgress(progress: LevelProgress) {
        gameDao.insertLevelProgress(progress)
    }

    suspend fun unlockLevel(levelId: Int) {
        gameDao.unlockLevel(levelId)
    }

    suspend fun resetAllProgress() {
        gameDao.resetAllProgress()
        // Ensure Level 1 stays unlocked after reset
        val level1 = gameDao.getLevelProgress(1)
        if (level1 != null) {
            gameDao.insertLevelProgress(level1.copy(isUnlocked = true, isCompleted = false, score = 0, bestTimeSeconds = 0, puzzleStateJson = ""))
        }
    }

    suspend fun initializeDefaultLevelsIfEmpty() {
        val defaultLevels = listOf(
            LevelProgress(
                levelId = 1,
                nameAr = "وسط الدار والياسمينة",
                nameEn = "The Traditional Courtyard",
                isUnlocked = true, // Unlocked by default
                isCompleted = false,
                bestTimeSeconds = 0L,
                score = 0
            ),
            LevelProgress(
                levelId = 2,
                nameAr = "الدويرة والمطبخ العتيق",
                nameEn = "The Traditional Kitchen",
                isUnlocked = false, // Locked until level 1 complete
                isCompleted = false,
                bestTimeSeconds = 0L,
                score = 0
            ),
            LevelProgress(
                levelId = 3,
                nameAr = "محراب الذاكرة ومقصورة الكنز",
                nameEn = "The Revolutionary Library",
                isUnlocked = false, // Locked until level 2 complete
                isCompleted = false,
                bestTimeSeconds = 0L,
                score = 0
            )
        )
        gameDao.insertInitialLevels(defaultLevels)
    }
}
