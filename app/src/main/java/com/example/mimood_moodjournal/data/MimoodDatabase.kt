package com.example.mimood_moodjournal.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MoodEntry::class], version = 1, exportSchema = false)
abstract class MimoodDatabase : RoomDatabase() {
    abstract fun moodDao(): MoodDao
    companion object {
        @Volatile private var INSTANCE: MimoodDatabase? = null
        fun getInstance(context: Context): MimoodDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext, MimoodDatabase::class.java, "mimood_database"
            ).build().also { INSTANCE = it }
        }
    }
}