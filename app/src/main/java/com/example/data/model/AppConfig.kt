package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_config")
data class AppConfig(
    @PrimaryKey val id: Int = 1,
    val selectedProvider: String = "GEMINI",
    val geminiApiKey: String = "",
    val geminiModel: String = "gemini-3.5-flash",
    val ollamaBaseUrl: String = "http://10.0.2.2:11434",
    val ollamaModel: String = "llama3.1",
    val openRouterApiKey: String = "",
    val openRouterModel: String = "meta-llama/llama-3.3-70b-instruct",
    val nousApiKey: String = "",
    val nousModel: String = "Hermes-3-Llama-3.1-70B",
    val remoteBaseUrl: String = "",
    val remoteApiKey: String = "",
    val remoteModel: String = "llama3.1"
)
