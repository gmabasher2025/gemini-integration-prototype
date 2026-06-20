package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Math Explorer",
    val ageGroup: Int = 1, // 1: 3-5, 2: 6-8, 3: 9-10
    val stars: Int = 10,
    val subitizingHighScore: Int = 0,
    val anzanHighScore: Int = 0,
    val suanpanHighScore: Int = 0,
    val olympiadHighScore: Int = 0,
    val mentalMathHighScore: Int = 0,
    val unlockedBadgesCsv: String = "Counting Novice" // comma-separated badges
)
