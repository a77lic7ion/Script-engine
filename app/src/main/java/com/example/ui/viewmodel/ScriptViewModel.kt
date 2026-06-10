package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppConfig
import com.example.data.model.ScriptHistory
import com.example.data.repository.ScriptRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScriptViewModel(private val repository: ScriptRepository) : ViewModel() {

    // --- Configurations & History from DB ---
    val appConfig: StateFlow<AppConfig?> = repository.configFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val scriptHistory: StateFlow<List<ScriptHistory>> = repository.historyFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Interactive UI State ---
    private val _briefInput = MutableStateFlow("")
    val briefInput: StateFlow<String> = _briefInput.asStateFlow()

    private val _expandedScript = MutableStateFlow("")
    val expandedScript: StateFlow<String> = _expandedScript.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationStatus = MutableStateFlow("")
    val generationStatus: StateFlow<String> = _generationStatus.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _activeHistoryItem = MutableStateFlow<ScriptHistory?>(null)
    val activeHistoryItem: StateFlow<ScriptHistory?> = _activeHistoryItem.asStateFlow()

    // --- State setters ---
    fun updateBriefInput(input: String) {
        _briefInput.value = input
    }

    fun selectHistoryItem(item: ScriptHistory?) {
        _activeHistoryItem.value = item
        if (item != null) {
            _briefInput.value = item.brief
            _expandedScript.value = item.fullScript
            _error.value = null
        } else {
            _briefInput.value = ""
            _expandedScript.value = ""
        }
    }

    // --- Configuration management operations ---
    fun updateProvider(provider: String) {
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.saveAppConfig(current.copy(selectedProvider = provider))
        }
    }

    fun updateConfigValue(updater: (AppConfig) -> AppConfig) {
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.saveAppConfig(updater(current))
        }
    }

    // --- Expansion Execution ---
    fun expandScript() {
        val input = _briefInput.value.trim()
        if (input.isEmpty()) return

        _isGenerating.value = true
        _error.value = null
        _expandedScript.value = ""
        _activeHistoryItem.value = null

        viewModelScope.launch {
            try {
                _generationStatus.value = "Setting patient lens..."
                kotlinx.coroutines.delay(1200)

                _generationStatus.value = "Tracing ancient patterns..."
                kotlinx.coroutines.delay(1200)

                _generationStatus.value = "Refining Attenborough narrative voice..."

                val result = repository.expandScript(input)

                _expandedScript.value = result

                // Automatically save generated script to Room History
                val title = extractTitleFromBrief(input)
                val config = repository.getAppConfig()
                val historyItem = ScriptHistory(
                    title = title,
                    brief = input,
                    fullScript = result,
                    provider = config.selectedProvider,
                    model = when (config.selectedProvider.uppercase()) {
                        "GEMINI" -> config.geminiModel
                        "OLLAMA" -> config.ollamaModel
                        "OPENROUTER" -> config.openRouterModel
                        "NOUS" -> config.nousModel
                        "REMOTE" -> config.remoteModel
                        else -> "unknown"
                    },
                    charCount = result.length
                )
                repository.insertHistory(historyItem)

            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: e.message ?: "An unknown generation error occurred."
            } finally {
                _isGenerating.value = false
                _generationStatus.value = ""
            }
        }
    }

    fun deleteHistory(item: ScriptHistory) {
        viewModelScope.launch {
            repository.deleteHistoryById(item.id)
            if (_activeHistoryItem.value?.id == item.id) {
                _activeHistoryItem.value = null
                _expandedScript.value = ""
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _activeHistoryItem.value = null
            _expandedScript.value = ""
        }
    }

    private fun extractTitleFromBrief(brief: String): String {
        val firstLine = brief.split("\n")
            .firstOrNull { it.trim().isNotEmpty() }
            ?.trim() ?: "Untitled Script"

        val clean = firstLine.replace(Regex("[#*_\\[\\]()#]"), "").trim()
        return if (clean.length > 30) {
            clean.take(28) + "..."
        } else {
            clean.ifEmpty { "Untitled Script" }
        }
    }
}
