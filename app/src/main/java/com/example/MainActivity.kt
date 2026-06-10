package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.network.ChatApiService
import com.example.data.repository.ScriptRepository
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScriptViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable standard Edge-to-Edge full bleed layout support
        enableEdgeToEdge()

        // Initialize dependencies
        val database = AppDatabase.getDatabase(applicationContext)
        val apiService = ChatApiService.create()
        val repository = ScriptRepository(
            configDao = database.configDao(),
            historyDao = database.scriptHistoryDao(),
            apiService = apiService
        )

        setContent {
            MyApplicationTheme {
                val scriptViewModel: ScriptViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return ScriptViewModel(repository) as T
                        }
                    }
                )

                MainScreen(viewModel = scriptViewModel)
            }
        }
    }
}
