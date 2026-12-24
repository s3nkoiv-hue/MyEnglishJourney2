package com.myenglishjourney.app.feature.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myenglishjourney.app.domain.repository.EntryRepository
import com.myenglishjourney.app.domain.repository.LearningSessionRepository
import com.myenglishjourney.app.domain.repository.TaxonomyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InsightsUiState(
    val entryCount: Int = 0,
    val categoryCount: Int = 0,
    val tagCount: Int = 0,
    val collectionCount: Int = 0,
    val sessionCount: Int = 0,
    val bookmarkedCount: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class InsightsViewModel(
    entryRepository: EntryRepository,
    taxonomyRepository: TaxonomyRepository,
    learningSessionRepository: LearningSessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val entryStats = combine(
                    entryRepository.observeEntryCount(),
                    entryRepository.observeBookmarkCount(),
                    taxonomyRepository.observeCategoryCount()
                ) { entries, bookmarks, categories -> Triple(entries, bookmarks, categories) }

                val libraryStats = combine(
                    taxonomyRepository.observeTagCount(),
                    taxonomyRepository.observeCollectionCount(),
                    learningSessionRepository.observeSessionCount()
                ) { tags, collections, sessions -> Triple(tags, collections, sessions) }

                combine(entryStats, libraryStats) { entries, library ->
                    InsightsUiState(
                        entryCount = entries.first,
                        bookmarkedCount = entries.second,
                        categoryCount = entries.third,
                        tagCount = library.first,
                        collectionCount = library.second,
                        sessionCount = library.third,
                        isLoading = false
                    )
                }.collect { state -> _uiState.value = state }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Unexpected error")
                }
            }
        }
    }
}
