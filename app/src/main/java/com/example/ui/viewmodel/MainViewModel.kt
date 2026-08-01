package com.example.ui.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.SavedPromptEntity
import com.example.data.model.StoryAnalysisResult
import com.example.data.model.StoryPreset
import com.example.data.model.UrduTextOption
import com.example.data.repository.ThumbnailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ThumbnailRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ThumbnailRepository(db.savedPromptDao())
    }

    // Input States
    private val _storyInput = MutableStateFlow("")
    val storyInput: StateFlow<String> = _storyInput.asStateFlow()

    private val _selectedLighting = MutableStateFlow("Natural Story Lighting")
    val selectedLighting: StateFlow<String> = _selectedLighting.asStateFlow()

    private val _selectedEmotionOverride = MutableStateFlow<String?>(null)
    val selectedEmotionOverride: StateFlow<String?> = _selectedEmotionOverride.asStateFlow()

    // Analysis States
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analysisResult = MutableStateFlow<StoryAnalysisResult?>(null)
    val analysisResult: StateFlow<StoryAnalysisResult?> = _analysisResult.asStateFlow()

    private val _selectedUrduOption = MutableStateFlow<UrduTextOption?>(null)
    val selectedUrduOption: StateFlow<UrduTextOption?> = _selectedUrduOption.asStateFlow()

    // Search Query State for History
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Room DB Saved History Flow
    val savedPrompts: StateFlow<List<SavedPromptEntity>> = repository.allSavedPrompts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onStoryInputChanged(text: String) {
        _storyInput.value = text
    }

    fun onLightingChanged(lighting: String) {
        _selectedLighting.value = lighting
    }

    fun onEmotionOverrideChanged(emotion: String?) {
        _selectedEmotionOverride.value = emotion
    }

    fun loadPreset(preset: StoryPreset) {
        _storyInput.value = preset.storyText
        _selectedEmotionOverride.value = preset.emotion
    }

    fun selectUrduOptionForCanvas(option: UrduTextOption) {
        _selectedUrduOption.value = option
    }

    fun analyzeStory() {
        val text = _storyInput.value.trim()
        if (text.isBlank()) {
            Toast.makeText(getApplication(), "Please enter or paste a story first!", Toast.LENGTH_SHORT).show()
            return
        }

        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val result = repository.analyzeStory(
                    storyText = text,
                    lighting = _selectedLighting.value,
                    emotionPreference = _selectedEmotionOverride.value
                )
                _analysisResult.value = result
                _selectedUrduOption.value = result.urduTextOptions.firstOrNull()
            } catch (e: Exception) {
                Toast.makeText(getApplication(), "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun saveCurrentResultToHistory() {
        val result = _analysisResult.value ?: return
        val snippet = _storyInput.value
        viewModelScope.launch {
            repository.savePrompt("Story Analysis", snippet, result)
            Toast.makeText(getApplication(), "Saved to Prompts History!", Toast.LENGTH_SHORT).show()
        }
    }

    fun deleteSavedPrompt(id: Long) {
        viewModelScope.launch {
            repository.deletePrompt(id)
            Toast.makeText(getApplication(), "Prompt Deleted", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleFavorite(entity: SavedPromptEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(entity)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}
