package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ComparisonEntity
import com.example.data.model.ChatMessage
import com.example.data.model.ComparisonResult
import com.example.data.repository.ComparisonRepository
import com.example.ui.util.AppLanguage
import com.example.ui.util.AppThemeMode
import com.example.ui.util.Strings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ComparisonRepository

    init {
        val db = AppDatabase.getInstance(application)
        repository = ComparisonRepository(db.comparisonDao())
    }

    val historyList: StateFlow<List<ComparisonEntity>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritesList: StateFlow<List<ComparisonEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Settings
    private val _language = MutableStateFlow(AppLanguage.INDONESIAN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(AppThemeMode.SYSTEM)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    fun strings(): Strings = Strings(_language.value)

    // Comparison Input State
    private val _itemsToCompare = MutableStateFlow(listOf("", ""))
    val itemsToCompare: StateFlow<List<String>> = _itemsToCompare.asStateFlow()

    private val _userContext = MutableStateFlow("")
    val userContext: StateFlow<String> = _userContext.asStateFlow()

    // Loading & Animation State
    private val _isComparing = MutableStateFlow(false)
    val isComparing: StateFlow<Boolean> = _isComparing.asStateFlow()

    private val _loadingStep = MutableStateFlow(0)
    val loadingStep: StateFlow<Int> = _loadingStep.asStateFlow()

    // Active Result State
    private val _currentResult = MutableStateFlow<ComparisonResult?>(null)
    val currentResult: StateFlow<ComparisonResult?> = _currentResult.asStateFlow()

    private val _currentEntityId = MutableStateFlow<Long?>(null)
    val currentEntityId: StateFlow<Long?> = _currentEntityId.asStateFlow()

    private val _isCurrentFavorite = MutableStateFlow(false)
    val isCurrentFavorite: StateFlow<Boolean> = _isCurrentFavorite.asStateFlow()

    // Chat / Ask AI State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAskingAi = MutableStateFlow(false)
    val isAskingAi: StateFlow<Boolean> = _isAskingAi.asStateFlow()

    // Error Handling
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var animationJob: Job? = null

    fun setLanguage(newLanguage: AppLanguage) {
        _language.value = newLanguage
    }

    fun setThemeMode(newTheme: AppThemeMode) {
        _themeMode.value = newTheme
    }

    fun updateItem(index: Int, text: String) {
        val list = _itemsToCompare.value.toMutableList()
        if (index in list.indices) {
            list[index] = text
            _itemsToCompare.value = list
        }
    }

    fun addItem() {
        if (_itemsToCompare.value.size < 6) {
            _itemsToCompare.value = _itemsToCompare.value + ""
        }
    }

    fun removeItem(index: Int) {
        if (_itemsToCompare.value.size > 2 && index in _itemsToCompare.value.indices) {
            val list = _itemsToCompare.value.toMutableList()
            list.removeAt(index)
            _itemsToCompare.value = list
        }
    }

    fun setUserContext(text: String) {
        _userContext.value = text
    }

    fun applyPreset(presetItems: List<String>) {
        _itemsToCompare.value = presetItems
    }

    fun appendContextChip(chip: String) {
        val current = _userContext.value.trim()
        if (current.isEmpty()) {
            _userContext.value = chip
        } else if (!current.contains(chip, ignoreCase = true)) {
            _userContext.value = "$current, $chip"
        }
    }

    fun startComparison() {
        val validItems = _itemsToCompare.value.map { it.trim() }.filter { it.isNotEmpty() }
        if (validItems.size < 2) {
            _errorMessage.value = strings().validationMinTwoItems
            return
        }

        _errorMessage.value = null
        _isComparing.value = true
        _loadingStep.value = 0
        _chatMessages.value = emptyList()

        // Animate loading steps
        animationJob?.cancel()
        animationJob = viewModelScope.launch {
            delay(1200)
            if (_isComparing.value) _loadingStep.value = 1
            delay(1500)
            if (_isComparing.value) _loadingStep.value = 2
        }

        viewModelScope.launch {
            val result = repository.compare(
                items = validItems,
                userContext = _userContext.value.trim().ifEmpty { null },
                language = _language.value.code
            )
            animationJob?.cancel()
            _isComparing.value = false

            result.onSuccess { (compResult, entityId) ->
                _currentResult.value = compResult
                _currentEntityId.value = entityId
                _isCurrentFavorite.value = false
            }.onFailure { ex ->
                _errorMessage.value = ex.message ?: "Oops, we couldn't complete the comparison. Please try again."
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun openHistoryItem(entity: ComparisonEntity) {
        viewModelScope.launch {
            val parsedResult = repository.parseEntityToResult(entity)
            if (parsedResult != null) {
                _currentResult.value = parsedResult
                _currentEntityId.value = entity.id
                _isCurrentFavorite.value = entity.isFavorite
                _chatMessages.value = emptyList()
            }
        }
    }

    fun toggleFavoriteCurrent() {
        val id = _currentEntityId.value ?: return
        val newFav = !_isCurrentFavorite.value
        _isCurrentFavorite.value = newFav
        viewModelScope.launch {
            repository.toggleFavorite(id, newFav)
        }
    }

    fun toggleFavoriteEntity(entity: ComparisonEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(entity.id, !entity.isFavorite)
            if (_currentEntityId.value == entity.id) {
                _isCurrentFavorite.value = !entity.isFavorite
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteComparison(id)
            if (_currentEntityId.value == id) {
                _currentResult.value = null
                _currentEntityId.value = null
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
            _currentResult.value = null
            _currentEntityId.value = null
        }
    }

    fun askAi(question: String) {
        val comparison = _currentResult.value ?: return
        val cleanQ = question.trim()
        if (cleanQ.isEmpty() || _isAskingAi.value) return

        val userMsg = ChatMessage(
            sender = "user",
            text = cleanQ,
            timestamp = System.currentTimeMillis()
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isAskingAi.value = true

        viewModelScope.launch {
            val result = repository.askAi(
                comparison = comparison,
                userQuestion = cleanQ,
                history = _chatMessages.value,
                language = _language.value.code
            )
            _isAskingAi.value = false

            result.onSuccess { answerText ->
                val aiMsg = ChatMessage(
                    sender = "ai",
                    text = answerText,
                    timestamp = System.currentTimeMillis()
                )
                _chatMessages.value = _chatMessages.value + aiMsg
            }.onFailure { ex ->
                val errorMsg = ChatMessage(
                    sender = "ai",
                    text = ex.message ?: "Could not get response from AI. Please try again.",
                    timestamp = System.currentTimeMillis()
                )
                _chatMessages.value = _chatMessages.value + errorMsg
            }
        }
    }

    fun resetToHome() {
        _currentResult.value = null
        _currentEntityId.value = null
        _errorMessage.value = null
        _chatMessages.value = emptyList()
    }
}
