package com.example.data.dao

import androidx.room.*
import com.example.data.entity.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)

    @Query("UPDATE user_profile SET stars = :stars WHERE id = 1")
    suspend fun updateStars(stars: Int)

    @Query("UPDATE user_profile SET subitizingHighScore = :score WHERE id = 1")
    suspend fun updateSubitizingScore(score: Int)

    @Query("UPDATE user_profile SET anzanHighScore = :score WHERE id = 1")
    suspend fun updateAnzanScore(score: Int)

    @Query("UPDATE user_profile SET suanpanHighScore = :score WHERE id = 1")
    suspend fun updateSuanpanScore(score: Int)

    @Query("UPDATE user_profile SET olympiadHighScore = :score WHERE id = 1")
    suspend fun updateOlympiadScore(score: Int)

    @Query("UPDATE user_profile SET unlockedBadgesCsv = :badges WHERE id = 1")
    suspend fun updateBadges(badges: String)
}
