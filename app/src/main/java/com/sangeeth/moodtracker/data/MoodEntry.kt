package com.sangeeth.moodtracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey
    val id: Long = System.currentTimeMillis(),
    val mood: String,
    val timestamp: String = SimpleDateFormat(
        "dd MMM yyyy, hh:mm a",
        Locale.getDefault()
    ).format(Date()),
    val note: String = ""
)

object MoodConstants {
    val availableMoods = listOf(
        "Happy 😊",
        "Calm 🙂",
        "Neutral 😐",
        "Sad 😟",
        "Anxious 😬"
    )

    fun getMoodColor(mood: String): androidx.compose.ui.graphics.Color {
        return when {
            mood.contains("Happy") -> androidx.compose.ui.graphics.Color(0xFF4CAF50)
            mood.contains("Calm") -> androidx.compose.ui.graphics.Color(0xFF2196F3)
            mood.contains("Neutral") -> androidx.compose.ui.graphics.Color(0xFF9E9E9E)
            mood.contains("Sad") -> androidx.compose.ui.graphics.Color(0xFF3F51B5)
            mood.contains("Anxious") -> androidx.compose.ui.graphics.Color(0xFFFF9800)
            else -> androidx.compose.ui.graphics.Color.Gray
        }
    }

    fun getMoodEmoji(mood: String): String {
        return when {
            mood.contains("Happy") -> "😊"
            mood.contains("Calm") -> "🙂"
            mood.contains("Neutral") -> "😐"
            mood.contains("Sad") -> "😟"
            mood.contains("Anxious") -> "😬"
            else -> "😐"
        }
    }
}