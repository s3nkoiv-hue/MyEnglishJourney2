package com.myenglishjourney.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.repository.EntryRepository
import com.myenglishjourney.app.domain.repository.TaxonomyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val recentEntries: List<Entry> = emptyList(),
    val entryCount: Int = 0,
    val categoryCount: Int = 0,
    val favoriteCount: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class HomeViewModel(
    entryRepository: EntryRepository,
    taxonomyRepository: TaxonomyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    entryRepository.observeRecentEntries(limit = 5),
                    entryRepository.observeEntryCount(),
                    entryRepository.observeFavoriteEntries(),
                    taxonomyRepository.observeCategoryCount()
                ) { recent, entryCount, favorites, categoryCount ->
                    HomeUiState(
                        recentEntries = recent,
                        entryCount = entryCount,
                        categoryCount = categoryCount,
                        favoriteCount = favorites.size,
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
