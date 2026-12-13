package com.example.mimood_moodjournal.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Query("SELECT * FROM mood_entries ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<MoodEntry>>
    @Query("SELECT * FROM mood_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): MoodEntry?
    @Insert suspend fun insert(entry: MoodEntry)
    @Update suspend fun update(entry: MoodEntry)
    @Delete suspend fun delete(entry: MoodEntry)
    @Query("""SELECT * FROM mood_entries
        WHERE mood LIKE '%' || :query || '%'
        OR note LIKE '%' || :query || '%'
        OR activity LIKE '%' || :query || '%'
        ORDER BY dateMillis DESC""")
    fun search(query: String): Flow<List<MoodEntry>>
}