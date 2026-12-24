package com.myenglishjourney.app.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.LocalAppContainer
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.EntryGridCard
import com.myenglishjourney.app.core.designsystem.components.EntryListItem
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.designsystem.components.MEJLayoutToggle
import com.myenglishjourney.app.core.designsystem.components.MEJLoading
import com.myenglishjourney.app.core.designsystem.components.MEJTopBar
import com.myenglishjourney.app.data.preferences.UserPreferencesStore
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.LibraryLayout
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

/** Which taxonomy facet drives a filtered entry list. */
enum class EntryListFilter { CATEGORY, TAG, COLLECTION }

data class EntryListUiState(
    val title: String = "",
    val subtitle: String? = null,
    val entries: List<Entry> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class EntryListViewModel(
    private val filter: EntryListFilter,
    private val filterId: Long,
    entryRepository: EntryRepository,
    taxonomyRepository: TaxonomyRepository,
    userPreferencesStore: UserPreferencesStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryListUiState())
    val uiState: StateFlow<EntryListUiState> = _uiState.asStateFlow()

    val layout: StateFlow<LibraryLayout> = userPreferencesStore.preferences
        .map { it.libraryLayout }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LibraryLayout.LIST)

    fun setLayout(layout: LibraryLayout) {
        viewModelScope.launch { userPreferencesStore.setLibraryLayout(layout) }
    }

    init {
        viewModelScope.launch {
            try {
                when (filter) {
                    EntryListFilter.CATEGORY -> combine(
                        entryRepository.observeEntriesInCategory(filterId),
                        taxonomyRepository.observeCategories()
                    ) { entries, categories ->
                        val category = categories.firstOrNull { it.id == filterId }
                        EntryListUiState(
                            title = category?.name ?: "",
                            subtitle = category?.description,
                            entries = entries,
                            isLoading = false
                        )
                    }.collect { state -> _uiState.value = state }

                    EntryListFilter.TAG -> combine(
                        entryRepository.observeEntriesWithTag(filterId),
                        taxonomyRepository.observeTags()
                    ) { entries, tags ->
                        val tag = tags.firstOrNull { it.id == filterId }
                        EntryListUiState(
                            title = tag?.name ?: "",
                            entries = entries,
                            isLoading = false
                        )
                    }.collect { state -> _uiState.value = state }

                    EntryListFilter.COLLECTION -> combine(
                        taxonomyRepository.observeEntriesInCollection(filterId),
                        taxonomyRepository.observeCollections()
                    ) { entries, collections ->
                        val collection = collections.firstOrNull { it.id == filterId }
                        EntryListUiState(
                            title = collection?.name ?: "",
                            subtitle = collection?.description,
                            entries = entries,
                            isLoading = false
                        )
                    }.collect { state -> _uiState.value = state }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Unexpected error")
                }
            }
        }
    }
}

/** Filtered entry list for one category, tag or collection. */
@Composable
fun EntryListScreen(
    filter: EntryListFilter,
    filterId: Long,
    onBack: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val container = LocalAppContainer.current
    val viewModel: EntryListViewModel = viewModel(
        key = "entry_list_${filter.name}_$filterId"
    ) {
        EntryListViewModel(
            filter = filter,
            filterId = filterId,
            entryRepository = container.entryRepository,
            taxonomyRepository = container.taxonomyRepository,
            userPreferencesStore = container.userPreferencesStore
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val layout by viewModel.layout.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        MEJTopBar(
            title = if (filter == EntryListFilter.TAG) "#${state.title}" else state.title,
            onBack = onBack,
            actions = {
                MEJLayoutToggle(layout = layout, onToggle = viewModel::setLayout)
            }
        )
        when {
            state.isLoading -> MEJLoading()
            state.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                MEJEmptyState(
                    title = stringResource(R.string.error_generic_title),
                    message = state.error ?: ""
                )
            }
            state.entries.isEmpty() -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(Spacing.lg),
                contentAlignment = Alignment.Center
            ) {
                MEJEmptyState(
                    title = stringResource(R.string.list_empty_title),
                    message = stringResource(R.string.list_empty_message)
                )
            }
            layout == LibraryLayout.GRID -> LazyVerticalGrid(
                columns = GridCells.Adaptive(160.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) { ListHeader(state) }
                gridItems(state.entries, key = { it.id }) { entry ->
                    EntryGridCard(entry = entry, onClick = { onOpenEntry(entry.id) })
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { ListHeader(state) }
                items(state.entries, key = { it.id }) { entry ->
                    EntryListItem(entry = entry, onClick = { onOpenEntry(entry.id) })
                }
            }
        }
    }
}

@Composable
private fun ListHeader(state: EntryListUiState) {
    Column(Modifier.padding(bottom = Spacing.md)) {
        state.subtitle?.let { subtitle ->
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(Spacing.xs))
        }
        Text(
            stringResource(R.string.list_count, state.entries.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
