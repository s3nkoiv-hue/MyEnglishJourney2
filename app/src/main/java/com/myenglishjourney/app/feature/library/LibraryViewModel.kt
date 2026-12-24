package com.myenglishjourney.app.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myenglishjourney.app.data.preferences.UserPreferencesStore
import com.myenglishjourney.app.domain.model.Category
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.KnowledgeCollection
import com.myenglishjourney.app.domain.model.LibraryLayout
import com.myenglishjourney.app.domain.model.Tag
import com.myenglishjourney.app.domain.repository.EntryRepository
import com.myenglishjourney.app.domain.repository.TaxonomyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Snapshot of the taxonomy side of the library (combined in one flow). */
private data class TaxonomySnapshot(
    val categories: List<Category>,
    val tags: List<Tag>,
    val collections: List<KnowledgeCollection>,
    val tagCounts: Map<Long, Int>,
    val collectionCounts: Map<Long, Int>
)

data class LibraryUiState(
    val categories: List<Category> = emptyList(),
    val categoryCounts: Map<Long, Int> = emptyMap(),
    val entries: List<Entry> = emptyList(),
    val favorites: List<Entry> = emptyList(),
    val collections: List<KnowledgeCollection> = emptyList(),
    val collectionCounts: Map<Long, Int> = emptyMap(),
    val tags: List<Tag> = emptyList(),
    val tagCounts: Map<Long, Int> = emptyMap(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class LibraryViewModel(
    entryRepository: EntryRepository,
    taxonomyRepository: TaxonomyRepository,
    userPreferencesStore: UserPreferencesStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    /** Persisted default layout; toggled from the library header. */
    val layout: StateFlow<LibraryLayout> = userPreferencesStore.preferences
        .map { it.libraryLayout }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LibraryLayout.LIST)

    fun setLayout(layout: LibraryLayout) {
        viewModelScope.launch { userPreferencesStore.setLibraryLayout(layout) }
    }

    init {
        viewModelScope.launch {
            try {
                val taxonomy = combine(
                    taxonomyRepository.observeCategories(),
                    taxonomyRepository.observeTags(),
                    taxonomyRepository.observeCollections(),
                    taxonomyRepository.observeTagCounts(),
                    taxonomyRepository.observeCollectionCounts()
                ) { categories, tags, collections, tagCounts, collectionCounts ->
                    TaxonomySnapshot(categories, tags, collections, tagCounts, collectionCounts)
                }

                val content = combine(
                    entryRepository.observeRecentEntries(limit = 200),
                    entryRepository.observeFavoriteEntries()
                ) { entries, favorites -> entries to favorites }

                combine(taxonomy, content) { tax, contentPair ->
                    val entries = contentPair.first
                    val favorites = contentPair.second
                    LibraryUiState(
                        categories = tax.categories,
                        categoryCounts = entries
                            .mapNotNull { it.categoryId }
                            .groupingBy { it }
                            .eachCount(),
                        entries = entries,
                        favorites = favorites,
                        collections = tax.collections,
                        collectionCounts = tax.collectionCounts,
                        tags = tax.tags,
                        tagCounts = tax.tagCounts,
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
