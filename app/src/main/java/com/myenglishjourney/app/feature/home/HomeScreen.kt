package com.myenglishjourney.app.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.LocalAppContainer
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.IconSize
import com.myenglishjourney.app.core.designsystem.LocalAnimationsEnabled
import com.myenglishjourney.app.core.designsystem.Motion
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.MEJBarChart
import com.myenglishjourney.app.core.designsystem.components.MEJButton
import com.myenglishjourney.app.core.designsystem.components.MEJCenteredContent
import com.myenglishjourney.app.core.designsystem.components.MEJCard
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.designsystem.components.MEJHeroCard
import com.myenglishjourney.app.core.designsystem.components.MEJIconButton
import com.myenglishjourney.app.core.designsystem.components.MEJScreenHeader
import com.myenglishjourney.app.core.designsystem.components.MEJSectionTitle
import com.myenglishjourney.app.core.designsystem.components.MEJStatCard
import com.myenglishjourney.app.core.designsystem.components.EntryListItem
import com.myenglishjourney.app.core.designsystem.components.MEJTypeIconTile
import com.myenglishjourney.app.core.designsystem.components.MEJButtonVariant
import com.myenglishjourney.app.core.util.TimeFormat
import java.time.LocalTime

/**
 * Dashboard: greeting, streak hero, quick stats, rotating language fact,
 * weekly activity preview, quick actions and recent entries.
 */
@Composable
fun HomeScreen(
    onOpenEntry: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAddWord: () -> Unit,
    onOpenRecordSession: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = LocalAppContainer.current
    val viewModel: HomeViewModel = viewModel {
        HomeViewModel(
            container.entryRepository,
            container.taxonomyRepository,
            container.learningSessionRepository
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MEJCenteredContent(modifier = modifier.statusBarsPadding()) {
        HomeContent(
            state = state,
            onShowNextFact = viewModel::nextFact,
            onOpenEntry = onOpenEntry,
            onOpenSettings = onOpenSettings,
            onOpenAddWord = onOpenAddWord,
            onOpenRecordSession = onOpenRecordSession,
            onOpenLibrary = onOpenLibrary,
            onOpenInsights = onOpenInsights,
            onOpenJournal = onOpenJournal
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onShowNextFact: () -> Unit,
    onOpenEntry: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAddWord: () -> Unit,
    onOpenRecordSession: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isLoading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.CircularProgressIndicator()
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
        item { HomeGreetingHeader(onOpenSettings) }
        item { HomeHeroCard(state, onOpenJournal) }
        item { HomeStatsRow(state) }
        item { HomeFactCard(state.fact, onShowNextFact) }
        item { HomeActivityCard(state, onOpenInsights) }
        item { HomeQuickActions(onOpenAddWord, onOpenRecordSession, onOpenLibrary) }
        item {
            MEJSectionTitle(
                text = stringResource(R.string.home_recent_entries),
                trailing = {
                    TextButton(onClick = onOpenLibrary) {
                        Text(stringResource(R.string.action_see_all))
                    }
                }
            )
        }
        if (state.recentEntries.isEmpty()) {
            item {
                MEJEmptyState(
                    title = stringResource(R.string.home_empty_title),
                    message = stringResource(R.string.home_empty_message)
                )
            }
        } else {
            items(state.recentEntries, key = { it.id }) { entry ->
                EntryListItem(entry = entry, onClick = { onOpenEntry(entry.id) })
            }
        }
    }
}

@Composable
private fun HomeGreetingHeader(onOpenSettings: () -> Unit) {
    MEJScreenHeader(
        title = greetingTitle(),
        subtitle = TimeFormat.formatDate(System.currentTimeMillis()),
        trailing = {
            MEJIconButton(
                icon = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.home_open_settings),
                onClick = onOpenSettings
            )
        }
    )
}

private fun greetingTitle(): String {
    val hour = LocalTime.now().hour
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
private fun HomeHeroCard(state: HomeUiState, onOpenJournal: () -> Unit) {
    MEJHeroCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_widget_streak),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(IconSize.lg)
            )
            Spacer(Modifier.width(Spacing.lg))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.home_hero_streak, state.streakDays),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(Spacing.xs))
                val summary = stringResource(R.string.home_hero_minutes, state.minutesToday) +
                    " \u00B7 " +
                    stringResource(R.string.home_hero_week_entries, state.newEntriesThisWeek)
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(Spacing.lg))
        MEJButton(
            text = stringResource(R.string.home_hero_cta),
            onClick = onOpenJournal,
            variant = MEJButtonVariant.FILLED,
            leadingIcon = Icons.Rounded.PlayArrow,
            modifier = Modifier.fillMaxWidth()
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
            label = stringResource(R.string.stat_favorites),
            value = state.favoriteCount.toString(),
            modifier = Modifier.weight(1f)
        )
        MEJStatCard(
            label = stringResource(R.string.stat_sessions),
            value = state.sessionCount.toString(),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HomeFactCard(fact: String, onShowNextFact: () -> Unit) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_widget_lightbulb),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(IconSize.md)
            )
            Spacer(Modifier.width(Spacing.sm))
            Text(
                stringResource(R.string.home_section_did_you_know),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(Spacing.md))
        val animationsEnabled = LocalAnimationsEnabled.current
        if (animationsEnabled) {
            AnimatedContent(
                targetState = fact,
                transitionSpec = {
                    fadeIn(tween(Motion.normal)) togetherWith fadeOut(tween(Motion.fast))
                },
                label = "fact"
            ) { currentFact ->
                Text(currentFact, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            Text(fact, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onShowNextFact) {
                Text(stringResource(R.string.action_next))
            }
        }
    }
}

@Composable
private fun HomeActivityCard(state: HomeUiState, onOpenInsights: () -> Unit) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        MEJSectionTitle(
            text = stringResource(R.string.home_section_activity),
            trailing = {
                TextButton(onClick = onOpenInsights) {
                    Text(stringResource(R.string.home_activity_view))
                }
            }
        )
        Spacer(Modifier.height(Spacing.md))
        if (state.minutesThisWeek == 0) {
            Text(
                stringResource(R.string.home_activity_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            MEJBarChart(
                values = state.weeklyMinutes,
                labels = state.weekLabels,
                highlightIndex = state.todayIndex,
                chartHeight = 96.dp
            )
        }
    }
}

@Composable
private fun HomeQuickActions(
    onOpenAddWord: () -> Unit,
    onOpenRecordSession: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        QuickActionCard(
            icon = Icons.Rounded.Create,
            title = stringResource(R.string.home_action_add_word),
            onClick = onOpenAddWord,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            icon = Icons.Rounded.DateRange,
            title = stringResource(R.string.home_action_record),
            onClick = onOpenRecordSession,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            icon = Icons.Rounded.Search,
            title = stringResource(R.string.home_action_browse),
            onClick = onOpenLibrary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            Modifier.padding(vertical = Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(IconSize.sm))
                }
            }
            Spacer(Modifier.height(Spacing.md))
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1
            )
        }
    }
}
