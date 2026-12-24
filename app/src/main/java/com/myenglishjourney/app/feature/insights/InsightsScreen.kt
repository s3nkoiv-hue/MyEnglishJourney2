package com.myenglishjourney.app.feature.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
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
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.designsystem.components.MEJStatCard

@Composable
fun InsightsScreen(modifier: Modifier = Modifier) {
    val container = LocalAppContainer.current
    val viewModel: InsightsViewModel = viewModel {
        InsightsViewModel(
            container.entryRepository,
            container.taxonomyRepository,
            container.learningSessionRepository
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    InsightsContent(state, modifier)
}

@Composable
private fun InsightsContent(state: InsightsUiState, modifier: Modifier = Modifier) {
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
        item {
            Column {
                Text(stringResource(R.string.insights_title), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    stringResource(R.string.insights_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (state.entryCount == 0 && state.sessionCount == 0) {
            item {
                MEJEmptyState(
                    title = stringResource(R.string.insights_empty_title),
                    message = stringResource(R.string.insights_empty_message)
                )
            }
        } else {
            val stats = listOf(
                stringResource(R.string.stat_entries) to state.entryCount,
                stringResource(R.string.stat_bookmarks) to state.bookmarkedCount,
                stringResource(R.string.stat_categories) to state.categoryCount,
                stringResource(R.string.stat_tags) to state.tagCount,
                stringResource(R.string.stat_collections) to state.collectionCount,
                stringResource(R.string.stat_sessions) to state.sessionCount
            )
            items(stats.chunked(2)) { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    pair.forEach { (label, value) ->
                        MEJStatCard(label = label, value = value.toString(), modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
