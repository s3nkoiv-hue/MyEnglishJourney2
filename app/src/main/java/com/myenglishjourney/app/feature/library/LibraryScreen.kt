package com.myenglishjourney.app.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.LocalAppContainer
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.MEJCard
import com.myenglishjourney.app.core.designsystem.components.MEJChip
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.designsystem.components.MEJSectionTitle

@Composable
fun LibraryScreen(modifier: Modifier = Modifier) {
    val container = LocalAppContainer.current
    val viewModel: LibraryViewModel = viewModel { LibraryViewModel(container.taxonomyRepository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LibraryContent(state, modifier)
}

@Composable
private fun LibraryContent(state: LibraryUiState, modifier: Modifier = Modifier) {
    if (state.isLoading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    state.error?.let { error ->
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            MEJEmptyState(title = stringResource(R.string.error_generic_title), message = error)
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item { MEJSectionTitle(stringResource(R.string.library_categories)) }
        if (state.categories.isEmpty()) {
            item { LibraryEmptyState() }
        } else {
            items(state.categories, key = { it.id }) { category ->
                MEJCard(modifier = Modifier.fillMaxWidth()) {
                    Text(category.name, style = MaterialTheme.typography.titleMedium)
                    category.description?.let { description ->
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { MEJSectionTitle(stringResource(R.string.library_collections)) }
        if (state.collections.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.library_empty_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.collections, key = { it.id }) { collection ->
                MEJCard(modifier = Modifier.fillMaxWidth()) {
                    Text(collection.name, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        item { MEJSectionTitle(stringResource(R.string.library_tags)) }
        if (state.tags.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.library_empty_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    items(state.tags, key = { it.id }) { tag -> MEJChip(tag.name) }
                }
            }
        }
    }
}

@Composable
private fun LibraryEmptyState() {
    MEJEmptyState(
        title = stringResource(R.string.library_empty_title),
        message = stringResource(R.string.library_empty_message)
    )
}
