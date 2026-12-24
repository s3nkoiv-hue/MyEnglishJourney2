package com.myenglishjourney.app.feature.journal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.util.TimeFormat
import com.myenglishjourney.app.core.util.labelRes
import com.myenglishjourney.app.domain.model.LearningSession

@Composable
fun JournalScreen(modifier: Modifier = Modifier) {
    val container = LocalAppContainer.current
    val viewModel: JournalViewModel = viewModel { JournalViewModel(container.learningSessionRepository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    JournalContent(state, modifier)
}

@Composable
private fun JournalContent(state: JournalUiState, modifier: Modifier = Modifier) {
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
            Text(stringResource(R.string.journal_title), style = MaterialTheme.typography.headlineSmall)
        }
        if (state.sessions.isEmpty()) {
            item {
                MEJEmptyState(
                    title = stringResource(R.string.journal_empty_title),
                    message = stringResource(R.string.journal_empty_message)
                )
            }
        } else {
            items(state.sessions, key = { it.id }) { session ->
                SessionRow(session)
            }
        }
    }
}

@Composable
private fun SessionRow(session: LearningSession) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        Text(session.title ?: stringResource(session.kind.labelRes()), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(Spacing.xs))
        val durationText = session.durationMinutes
            ?.let { stringResource(R.string.journal_session_duration, it) }
        val meta = listOfNotNull(
            stringResource(session.kind.labelRes()),
            TimeFormat.formatDateTime(session.startedAt),
            durationText
        ).joinToString(" \u00B7 ")
        Text(
            meta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
