package com.myenglishjourney.app.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.LocalAppContainer
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.designsystem.components.MEJIconButton
import com.myenglishjourney.app.core.designsystem.components.MEJSearchField
import com.myenglishjourney.app.core.designsystem.components.MEJSectionTitle
import com.myenglishjourney.app.core.designsystem.components.EntryListItem
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.repository.EntryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class SearchViewModel(
    entryRepository: EntryRepository
) : ViewModel() {

    val query = MutableStateFlow("")

    /** Live results for the current query (debounced to keep typing smooth). */
    val results: StateFlow<List<Entry>> = query
        .debounce(250)
        .distinctUntilChanged()
        .flatMapLatest { q ->
            if (q.isBlank()) flowOf(emptyList()) else entryRepository.searchEntries(q)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Recent entries shown as suggestions while the query is empty. */
    val suggestions: StateFlow<List<Entry>> = entryRepository.observeRecentEntries(limit = 5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onQueryChange(value: String) {
        query.value = value
    }
}

/** Full-screen search with instant results and recent-entry suggestions. */
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val container = LocalAppContainer.current
    val viewModel: SearchViewModel = viewModel { SearchViewModel(container.entryRepository) }
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()

    val focusRequester = remember { FocusRequester() }

    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                start = Spacing.sm,
                end = Spacing.lg,
                top = Spacing.sm
            )
        ) {
            MEJIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                onClick = onBack
            )
            Spacer(Modifier.width(Spacing.sm))
            MEJSearchField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = stringResource(R.string.search_placeholder),
                focusRequester = focusRequester
            )
        }
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
        if (query.isBlank()) {
            NoQueryContent(suggestions = suggestions, onOpenEntry = onOpenEntry)
        } else {
            ResultsContent(results = results, onOpenEntry = onOpenEntry)
        }
    }
}

@Composable
private fun NoQueryContent(
    suggestions: List<Entry>,
    onOpenEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (suggestions.isEmpty()) {
        Box(
            modifier
                .fillMaxSize()
                .padding(Spacing.lg),
            contentAlignment = Alignment.Center
        ) {
            MEJEmptyState(
                title = stringResource(R.string.search_no_query_title),
                message = stringResource(R.string.search_no_query_message)
            )
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item { MEJSectionTitle(stringResource(R.string.search_suggestions)) }
        items(suggestions, key = { it.id }) { entry ->
            EntryListItem(entry = entry, onClick = { onOpenEntry(entry.id) })
        }
    }
}

@Composable
private fun ResultsContent(
    results: List<Entry>,
    onOpenEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (results.isEmpty()) {
        Box(
            modifier
                .fillMaxSize()
                .padding(Spacing.lg),
            contentAlignment = Alignment.Center
        ) {
            MEJEmptyState(
                title = stringResource(R.string.search_empty_title),
                message = stringResource(R.string.search_empty_message)
            )
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item {
            Text(
                stringResource(R.string.search_results_count, results.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(results, key = { it.id }) { entry ->
            EntryListItem(entry = entry, onClick = { onOpenEntry(entry.id) })
        }
    }
}
