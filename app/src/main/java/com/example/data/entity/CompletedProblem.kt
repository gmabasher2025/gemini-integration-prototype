package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_problems")
data class CompletedProblem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val optionsCsv: String,
    val correctAnswer: String,
    val explanation: String,
    val userAnswer: String,
    val isCorrect: Boolean,
    val module: String = "Olympiad",
    val timestamp: Long = System.currentTimeMillis()
)
