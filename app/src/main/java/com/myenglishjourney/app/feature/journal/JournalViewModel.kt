package com.myenglishjourney.app.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myenglishjourney.app.domain.model.LearningSession
import com.myenglishjourney.app.domain.repository.LearningSessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JournalUiState(
    val sessions: List<LearningSession> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class JournalViewModel(
    learningSessionRepository: LearningSessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                learningSessionRepository.observeRecentSessions(limit = 20)
                    .collect { sessions ->
                        _uiState.update { it.copy(sessions = sessions, isLoading = false) }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Unexpected error")
                }
            }
        }
    }
}
