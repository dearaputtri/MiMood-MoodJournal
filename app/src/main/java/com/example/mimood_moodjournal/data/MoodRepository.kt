package com.example.mimood_moodjournal.data

class MoodRepository(private val dao: MoodDao) {
    val entries = dao.observeAll()
    fun search(query: String) = dao.search(query)
    suspend fun getById(id: Int) = dao.getById(id)
    suspend fun insert(entry: MoodEntry) = dao.insert(entry)
    suspend fun update(entry: MoodEntry) = dao.update(entry)
    suspend fun delete(entry: MoodEntry) = dao.delete(entry)
}