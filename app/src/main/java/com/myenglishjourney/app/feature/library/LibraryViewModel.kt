package com.myenglishjourney.app.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myenglishjourney.app.domain.model.Category
import com.myenglishjourney.app.domain.model.KnowledgeCollection
import com.myenglishjourney.app.domain.model.Tag
import com.myenglishjourney.app.domain.repository.TaxonomyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val categories: List<Category> = emptyList(),
    val collections: List<KnowledgeCollection> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class LibraryViewModel(
    taxonomyRepository: TaxonomyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    taxonomyRepository.observeCategories(),
                    taxonomyRepository.observeCollections(),
                    taxonomyRepository.observeTags()
                ) { categories, collections, tags ->
                    LibraryUiState(
                        categories = categories,
                        collections = collections,
                        tags = tags,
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
