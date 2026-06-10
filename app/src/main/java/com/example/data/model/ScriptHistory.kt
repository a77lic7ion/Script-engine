package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "script_history")
data class ScriptHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val brief: String,
    val fullScript: String,
    val provider: String,
    val model: String,
    val charCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)
