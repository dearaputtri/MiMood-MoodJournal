package com.example.mimood_moodjournal.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mimood_moodjournal.R

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mood: String,
    val note: String,
    val activity: String,
    val dateMillis: Long,
    val createdAt: Long = System.currentTimeMillis()
)

data class MoodMeta(
    val name: String,
    val score: Int,
    @DrawableRes val iconRes: Int,
    val primaryColor: Color,
    val pastelLight: Color,
    val pastelDark: Color
)

object MoodTypes {
    // Urutan untuk pemilih di layar Tulis Jurnal (Kesal -> Murung -> Biasa -> Tenang -> Ceria)
    val orderedForPicker = listOf(
        MoodMeta("Kesal", 1, R.drawable.ic_mood_kesal, Color(0xFFEF5B5B), Color(0xFFFFD8DC), Color(0xFF4B2328)),
        MoodMeta("Murung", 2, R.drawable.ic_mood_murung, Color(0xFFFF8A3D), Color(0xFFFFDFC4), Color(0xFF4A3122)),
        MoodMeta("Biasa", 3, R.drawable.ic_mood_biasa, Color(0xFF6FB6FF), Color(0xFFD6EAFF), Color(0xFF213752)),
        MoodMeta("Tenang", 4, R.drawable.ic_mood_tenang, Color(0xFFFFD23F), Color(0xFFFFF1B8), Color(0xFF463D1C)),
        MoodMeta("Ceria", 5, R.drawable.ic_mood_ceria, Color(0xFF6FD36B), Color(0xFFCAF4B1), Color(0xFF223F28))
    )

    // Urutan untuk Koleksi Ekspresi & Statistik (Ceria -> Tenang -> Biasa -> Murung -> Kesal)
    val orderedForCollection = orderedForPicker.reversed()

    val all: List<String> = orderedForCollection.map { it.name }

    fun meta(mood: String): MoodMeta =
        orderedForCollection.find { it.name.equals(mood, ignoreCase = true) } ?: orderedForCollection[1]
}