package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.entity.UserProfile
import com.example.data.entity.CompletedProblem
import com.example.data.dao.UserProfileDao
import com.example.data.dao.CompletedProblemDao

@Database(entities = [UserProfile::class, CompletedProblem::class], version = 3, exportSchema = false)
abstract class MathAppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun completedProblemDao(): CompletedProblemDao

    companion object {
        @Volatile
        private var INSTANCE: MathAppDatabase? = null

        fun getDatabase(context: Context): MathAppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MathAppDatabase::class.java,
                    "math_wizard_db"
                )
                .fallbackToDestructiveMigration() // ensure upgrade paths do not crash in dev container
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
