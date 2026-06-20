package com.example.data.repository

import com.example.data.dao.CompletedProblemDao
import com.example.data.dao.UserProfileDao
import com.example.data.entity.CompletedProblem
import com.example.data.entity.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class MathRepository(
    private val userProfileDao: UserProfileDao,
    private val completedProblemDao: CompletedProblemDao
) {
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    val allCompletedProblems: Flow<List<CompletedProblem>> = completedProblemDao.getAllCompletedProblems()

    suspend fun ensureProfileExists() {
        val existing = userProfileDao.getUserProfileDirect()
        if (existing == null) {
            userProfileDao.insertOrUpdateProfile(UserProfile())
        }
    }

    suspend fun saveCompletedProblem(problem: CompletedProblem) {
        completedProblemDao.insertCompletedProblem(problem)
        
        // Also update stars on successful completion
        if (problem.isCorrect) {
            val profile = userProfileDao.getUserProfileDirect() ?: UserProfile()
            // Award 5 stars for a correct answer!
            val updatedStars = profile.stars + 5
            
            // Check if certain counts unlock achievements/badges
            val currentBadges = profile.unlockedBadgesCsv.split(",").toMutableSet()
            if (updatedStars >= 30) currentBadges.add("Subitizing Prodigy")
            if (updatedStars >= 60) currentBadges.add("Soroban Sensei")
            if (updatedStars >= 100) currentBadges.add("Speed Specialist")
            if (updatedStars >= 150) currentBadges.add("Vedic Sage")
            if (updatedStars >= 200) currentBadges.add("Olympiad Overlord")
            
            userProfileDao.insertOrUpdateProfile(
                profile.copy(
                    stars = updatedStars,
                    unlockedBadgesCsv = currentBadges.joinToString(",")
                )
            )
        }
    }

    suspend fun adjustStars(delta: Int) {
        val profile = userProfileDao.getUserProfileDirect() ?: return
        val newStars = (profile.stars + delta).coerceAtLeast(0)
        userProfileDao.updateStars(newStars)
    }

    suspend fun updateAgeGroup(ageGroup: Int) {
        val profile = userProfileDao.getUserProfileDirect() ?: return
        userProfileDao.insertOrUpdateProfile(profile.copy(ageGroup = ageGroup))
    }

    suspend fun updateProfileName(name: String) {
        val profile = userProfileDao.getUserProfileDirect() ?: return
        userProfileDao.insertOrUpdateProfile(profile.copy(name = name))
    }

    suspend fun updateSubitizingHighScore(score: Int) {
        val profile = userProfileDao.getUserProfileDirect() ?: return
        if (score > profile.subitizingHighScore) {
            val currentBadges = profile.unlockedBadgesCsv.split(",").toMutableSet()
            if (score >= 10) currentBadges.add("Counting Comet")
            userProfileDao.insertOrUpdateProfile(
                profile.copy(
                    subitizingHighScore = score,
                    unlockedBadgesCsv = currentBadges.joinToString(",")
                )
            )
        }
    }

    suspend fun updateAnzanHighScore(score: Int) {
        val profile = userProfileDao.getUserProfileDirect() ?: return
        if (score > profile.anzanHighScore) {
            val currentBadges = profile.unlockedBadgesCsv.split(",").toMutableSet()
            if (score >= 10) currentBadges.add("Anzan Anchor")
            userProfileDao.insertOrUpdateProfile(
                profile.copy(
                    anzanHighScore = score,
                    unlockedBadgesCsv = currentBadges.joinToString(",")
                )
            )
        }
    }

    suspend fun updateSuanpanHighScore(score: Int) {
        val profile = userProfileDao.getUserProfileDirect() ?: return
        if (score > profile.suanpanHighScore) {
            val currentBadges = profile.unlockedBadgesCsv.split(",").toMutableSet()
            if (score >= 10) currentBadges.add("Speed Demon")
            userProfileDao.insertOrUpdateProfile(
                profile.copy(
                    suanpanHighScore = score,
                    unlockedBadgesCsv = currentBadges.joinToString(",")
                )
            )
        }
    }

    suspend fun updateOlympiadHighScore(score: Int) {
        val profile = userProfileDao.getUserProfileDirect() ?: return
        if (score > profile.olympiadHighScore) {
            val currentBadges = profile.unlockedBadgesCsv.split(",").toMutableSet()
            if (score >= 5) currentBadges.add("Olympiad Wizard")
            userProfileDao.insertOrUpdateProfile(
                profile.copy(
                    olympiadHighScore = score,
                    unlockedBadgesCsv = currentBadges.joinToString(",")
                )
            )
        }
    }

    suspend fun updateMentalMathHighScore(score: Int) {
        val profile = userProfileDao.getUserProfileDirect() ?: return
        if (score > profile.mentalMathHighScore) {
            val currentBadges = profile.unlockedBadgesCsv.split(",").toMutableSet()
            if (score >= 10) currentBadges.add("Mental Math Master")
            userProfileDao.insertOrUpdateProfile(
                profile.copy(
                    mentalMathHighScore = score,
                    unlockedBadgesCsv = currentBadges.joinToString(",")
                )
            )
        }
    }

    suspend fun resetAllData() {
        completedProblemDao.clearHistory()
        userProfileDao.insertOrUpdateProfile(UserProfile(id = 1))
    }
}
