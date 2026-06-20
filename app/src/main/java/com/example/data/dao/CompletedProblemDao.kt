package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.CompletedProblem
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletedProblemDao {
    @Query("SELECT * FROM completed_problems ORDER BY timestamp DESC")
    fun getAllCompletedProblems(): Flow<List<CompletedProblem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedProblem(problem: CompletedProblem)

    @Query("DELETE FROM completed_problems")
    suspend fun clearHistory()
}
