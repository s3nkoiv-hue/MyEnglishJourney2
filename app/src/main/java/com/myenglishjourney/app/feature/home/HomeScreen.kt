package com.myenglishjourney.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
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
import com.myenglishjourney.app.core.designsystem.components.MEJStatCard
import com.myenglishjourney.app.core.util.TimeFormat
import com.myenglishjourney.app.core.util.labelRes
import com.myenglishjourney.app.domain.model.Entry

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val container = LocalAppContainer.current
    val viewModel: HomeViewModel = viewModel {
        HomeViewModel(container.entryRepository, container.taxonomyRepository)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(state, modifier)
}

@Composable
private fun HomeContent(state: HomeUiState, modifier: Modifier = Modifier) {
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
        item { HomeHeader() }
        item { HomeStatsRow(state) }
        item { MEJSectionTitle(stringResource(R.string.home_recent_entries)) }
        if (state.recentEntries.isEmpty()) {
            item {
                MEJEmptyState(
                    title = stringResource(R.string.home_empty_title),
                    message = stringResource(R.string.home_empty_message)
                )
            }
        } else {
            items(state.recentEntries, key = { it.id }) { entry ->
                EntryRow(entry)
            }
        }
    }
}

@Composable
private fun HomeHeader() {
    Column {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(Spacing.xs))
        Text(
            TimeFormat.formatDate(System.currentTimeMillis()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HomeStatsRow(state: HomeUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        MEJStatCard(
            label = stringResource(R.string.stat_entries),
            value = state.entryCount.toString(),
            modifier = Modifier.weight(1f)
        )
        MEJStatCard(
            label = stringResource(R.string.stat_categories),
            value = state.categoryCount.toString(),
            modifier = Modifier.weight(1f)
        )
        MEJStatCard(
            label = stringResource(R.string.stat_favorites),
            value = state.favoriteCount.toString(),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun EntryRow(entry: Entry) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = androidx.compose.ui.Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                Text(entry.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.xs))
                val meta = listOfNotNull(
                    entry.categoryName,
                    TimeFormat.formatDate(entry.updatedAt)
                ).joinToString(" \u00B7 ")
                Text(
                    meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(Spacing.xs))
            MEJChip(text = stringResource(entry.type.labelRes()))
        }
    }
}
