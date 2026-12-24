package com.myenglishjourney.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myenglishjourney.app.core.util.RelativeDates
import com.myenglishjourney.app.demo.DemoContent
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.LearningSession
import com.myenglishjourney.app.domain.repository.EntryRepository
import com.myenglishjourney.app.domain.repository.LearningSessionRepository
import com.myenglishjourney.app.domain.repository.TaxonomyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val RECENT_ENTRIES_SHOWN = 5
private const val WEEK_LENGTH = 7

/**
 * Dashboard state. All figures are derived from the local database:
 * streak, weekly minutes and "new this week" are computed in the ViewModel
 * so the UI layer stays declarative and cheap.
 */
data class HomeUiState(
    val recentEntries: List<Entry> = emptyList(),
    val entryCount: Int = 0,
    val categoryCount: Int = 0,
    val favoriteCount: Int = 0,
    val sessionCount: Int = 0,
    val streakDays: Int = 0,
    val minutesToday: Int = 0,
    val minutesThisWeek: Int = 0,
    val newEntriesThisWeek: Int = 0,
    val weeklyMinutes: List<Float> = emptyList(),
    val weekLabels: List<String> = emptyList(),
    val todayIndex: Int = -1,
    val fact: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

class HomeViewModel(
    entryRepository: EntryRepository,
    taxonomyRepository: TaxonomyRepository,
    learningSessionRepository: LearningSessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val factIndex = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            try {
                val content = combine(
                    entryRepository.observeRecentEntries(limit = 100),
                    entryRepository.observeEntryCount(),
                    entryRepository.observeFavoriteEntries(),
                    taxonomyRepository.observeCategoryCount(),
                    learningSessionRepository.observeRecentSessions(limit = 60)
                ) { recent, entryCount, favorites, categoryCount, sessions ->
                    buildState(recent, entryCount, favorites.size, categoryCount, sessions)
                }
                combine(content, factIndex) { state, index ->
                    state.copy(fact = DemoContent.languageFacts[index])
                }.collect { state -> _uiState.value = state }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Unexpected error")
                }
            }
        }
    }

    /** Advances the "Did you know" widget to the next demo fact. */
    fun nextFact() {
        factIndex.update { (it + 1) % DemoContent.languageFacts.size }
    }

    private fun buildState(
        recent: List<Entry>,
        entryCount: Int,
        favoriteCount: Int,
        categoryCount: Int,
        sessions: List<LearningSession>
    ): HomeUiState {
        val today = RelativeDates.today()
        val weekStart = today.minusDays((WEEK_LENGTH - 1).toLong())
        val weekly = (0 until WEEK_LENGTH).map { offset ->
            val day = weekStart.plusDays(offset.toLong())
            sessions
                .filter { RelativeDates.toLocalDate(it.startedAt) == day }
                .sumOf { it.durationMinutes ?: 0 }
                .toFloat()
        }
        return HomeUiState(
            recentEntries = recent.take(RECENT_ENTRIES_SHOWN),
            entryCount = entryCount,
            categoryCount = categoryCount,
            favoriteCount = favoriteCount,
            sessionCount = sessions.size,
            streakDays = streakDaysFrom(sessions),
            minutesToday = weekly.last().toInt(),
            minutesThisWeek = weekly.sum().toInt(),
            newEntriesThisWeek = recent.count { RelativeDates.toLocalDate(it.createdAt) >= weekStart },
            weeklyMinutes = weekly,
            weekLabels = (0 until WEEK_LENGTH).map { offset ->
                RelativeDates.weekDayLabel(weekStart.plusDays(offset.toLong())).take(1)
            },
            todayIndex = WEEK_LENGTH - 1,
            isLoading = false
        )
    }

    /**
     * Consecutive days with at least one recorded session. A streak that was
     * alive yesterday still counts today (you can still keep it alive).
     */
    private fun streakDaysFrom(sessions: List<LearningSession>): Int {
        val activeDays = sessions.map { RelativeDates.toLocalDate(it.startedAt) }.toSet()
        var cursor = RelativeDates.today()
        if (cursor !in activeDays) cursor = cursor.minusDays(1)
        var streak = 0
        while (cursor in activeDays) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
