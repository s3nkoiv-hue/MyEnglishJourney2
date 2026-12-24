package com.myenglishjourney.app.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myenglishjourney.app.LocalAppContainer
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.IconSize
import com.myenglishjourney.app.core.designsystem.LocalAnimationsEnabled
import com.myenglishjourney.app.core.designsystem.Motion
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.designsystem.components.EntryListItem
import com.myenglishjourney.app.core.designsystem.components.MEJButton
import com.myenglishjourney.app.core.designsystem.components.MEJButtonVariant
import com.myenglishjourney.app.core.designsystem.components.MEJCard
import com.myenglishjourney.app.core.designsystem.components.MEJCenteredContent
import com.myenglishjourney.app.core.designsystem.components.MEJChip
import com.myenglishjourney.app.core.designsystem.components.MEJEmptyState
import com.myenglishjourney.app.core.designsystem.components.MEJHeroCard
import com.myenglishjourney.app.core.designsystem.components.MEJIconButton
import com.myenglishjourney.app.core.designsystem.components.MEJInfoBanner
import com.myenglishjourney.app.core.designsystem.components.MEJLoading
import com.myenglishjourney.app.core.designsystem.components.MEJScreenHeader
import com.myenglishjourney.app.core.designsystem.components.MEJSectionTitle
import com.myenglishjourney.app.core.designsystem.components.MEJStatCard
import com.myenglishjourney.app.core.util.RelativeDates
import com.myenglishjourney.app.domain.model.ActivityCalendarMode
import com.myenglishjourney.app.domain.model.DashboardConfig
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.HomeWidget
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * Home dashboard: a personalized stack of data-driven widgets. The welcome
 * header is fixed; every widget below can be added, removed and reordered in
 * edit mode, and the layout is persisted in DataStore. All numbers come from
 * the local database — widgets hide themselves behind honest empty states
 * until real content exists.
 */
@Composable
fun HomeScreen(
    onOpenEntry: (Long) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCategory: (Long) -> Unit,
    onOpenAddEditor: (EntryType) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenInsights: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = LocalAppContainer.current
    val viewModel: HomeViewModel = viewModel {
        HomeViewModel(
            entryRepository = container.entryRepository,
            taxonomyRepository = container.taxonomyRepository,
            learningSessionRepository = container.learningSessionRepository,
            userPreferencesStore = container.userPreferencesStore
        )
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val actions = HomeActions(
        onOpenEntry = onOpenEntry,
        onOpenSearch = onOpenSearch,
        onOpenCategory = onOpenCategory,
        onOpenAddEditor = onOpenAddEditor,
        onOpenLibrary = onOpenLibrary,
        onOpenJournal = onOpenJournal,
        onOpenInsights = onOpenInsights,
        onMoveWidgetUp = viewModel::moveWidgetUp,
        onMoveWidgetDown = viewModel::moveWidgetDown,
        onRemoveWidget = viewModel::removeWidget,
        onAddWidget = viewModel::addWidget,
        onSetRecentLimit = viewModel::setRecentlyAddedLimit,
        onSetCalendarMode = viewModel::setActivityCalendarMode,
        onNextFact = viewModel::nextFact
    )

    MEJCenteredContent(modifier = modifier.statusBarsPadding()) {
        HomeContent(state = state, actions = actions)
    }
}

/** Every dashboard interaction, bundled so widget composables stay readable. */
private data class HomeActions(
    val onOpenEntry: (Long) -> Unit,
    val onOpenSearch: () -> Unit,
    val onOpenCategory: (Long) -> Unit,
    val onOpenAddEditor: (EntryType) -> Unit,
    val onOpenLibrary: () -> Unit,
    val onOpenJournal: () -> Unit,
    val onOpenInsights: () -> Unit,
    val onMoveWidgetUp: (HomeWidget) -> Unit,
    val onMoveWidgetDown: (HomeWidget) -> Unit,
    val onRemoveWidget: (HomeWidget) -> Unit,
    val onAddWidget: (HomeWidget) -> Unit,
    val onSetRecentLimit: (Int) -> Unit,
    val onSetCalendarMode: (ActivityCalendarMode) -> Unit,
    val onNextFact: () -> Unit
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeContent(state: HomeUiState, actions: HomeActions) {
    var editMode by rememberSaveable { mutableStateOf(false) }

    if (state.isLoading) {
        MEJLoading()
        return
    }
    state.error?.let { error ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            MEJEmptyState(title = stringResource(R.string.error_generic_title), message = error)
        }
        return
    }

    val animationsEnabled = LocalAnimationsEnabled.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, top = Spacing.lg, bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item(key = "welcome") { HomeWelcomeHeader(editMode = editMode, onToggleEditMode = { editMode = !editMode }) }
        if (editMode) {
            item(key = "edit_banner") { HomeEditBanner(onDone = { editMode = false }) }
        }
        items(state.config.widgets, key = { it.name }) { widget ->
            val index = state.config.widgets.indexOf(widget)
            Column(
                Modifier.then(
                    if (animationsEnabled) Modifier.animateItem() else Modifier
                )
            ) {
                HomeWidgetSlot(
                    widget = widget,
                    state = state,
                    actions = actions,
                    editMode = editMode,
                    index = index,
                    count = state.config.widgets.size
                )
            }
        }
        if (editMode) {
            item(key = "add_widget") { HomeAddWidgetSection(state.config.widgets, actions.onAddWidget) }
        }
    }
}

// ---- Fixed welcome header ----

@Composable
private fun HomeWelcomeHeader(editMode: Boolean, onToggleEditMode: () -> Unit) {
    MEJScreenHeader(
        title = greetingTitle(),
        subtitle = remember { RelativeDates.dayDateLabel(System.currentTimeMillis()) },
        trailing = {
            androidx.compose.material3.IconButton(onClick = onToggleEditMode) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.home_customize_dashboard),
                    tint = if (editMode) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        androidx.compose.material3.LocalContentColor.current
                    }
                )
            }
        }
    )
}

private fun greetingTitle(): String {
    val hour = java.time.LocalTime.now().hour
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
private fun HomeEditBanner(onDone: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        MEJInfoBanner(
            text = stringResource(R.string.home_edit_banner),
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onDone) {
            Text(stringResource(R.string.home_edit_done))
        }
    }
}

// ---- Widget slot and edit frame ----

@Composable
private fun HomeWidgetSlot(
    widget: HomeWidget,
    state: HomeUiState,
    actions: HomeActions,
    editMode: Boolean,
    index: Int,
    count: Int
) {
    if (editMode) {
        Column {
            WidgetEditControls(
                widget = widget,
                index = index,
                count = count,
                onMoveUp = { actions.onMoveWidgetUp(widget) },
                onMoveDown = { actions.onMoveWidgetDown(widget) },
                onRemove = { actions.onRemoveWidget(widget) }
            )
            Spacer(Modifier.height(Spacing.xs))
            WidgetContent(widget, state, actions, editMode)
        }
    } else {
        WidgetContent(widget, state, actions, editMode)
    }
}

@Composable
private fun WidgetEditControls(
    widget: HomeWidget,
    index: Int,
    count: Int,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(widget.labelRes()),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        MEJIconButton(
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDescription = stringResource(R.string.home_widget_move_up),
            onClick = onMoveUp,
            enabled = index > 0
        )
        MEJIconButton(
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = stringResource(R.string.home_widget_move_down),
            onClick = onMoveDown,
            enabled = index < count - 1
        )
        MEJIconButton(
            icon = Icons.Rounded.Clear,
            contentDescription = stringResource(R.string.home_widget_remove),
            onClick = onRemove
        )
    }
}

@Composable
private fun WidgetContent(
    widget: HomeWidget,
    state: HomeUiState,
    actions: HomeActions,
    editMode: Boolean
) {
    when (widget) {
        HomeWidget.STREAK -> StreakWidget(state, actions.onOpenJournal)
        HomeWidget.LEARNING_OVERVIEW -> LearningOverviewWidget(state)
        HomeWidget.DID_YOU_KNOW -> DidYouKnowWidget(state.fact, actions)
        HomeWidget.RECENTLY_ADDED -> RecentlyAddedWidget(state, actions, editMode)
        HomeWidget.QUICK_ACCESS -> QuickAccessWidget(state, actions)
        HomeWidget.CONTINUE_EXPLORING -> ContinueExploringWidget(state, actions)
        HomeWidget.ACTIVITY_CALENDAR -> ActivityCalendarWidget(state, actions, editMode)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeAddWidgetSection(
    currentWidgets: List<HomeWidget>,
    onAddWidget: (HomeWidget) -> Unit
) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        MEJSectionTitle(text = stringResource(R.string.home_add_widget))
        Spacer(Modifier.height(Spacing.md))
        val missing = HomeWidget.entries.filter { it !in currentWidgets }
        if (missing.isEmpty()) {
            Text(
                stringResource(R.string.home_add_widget_all_added),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                missing.forEach { widget ->
                    MEJChip(
                        text = "+ " + stringResource(widget.labelRes()),
                        onClick = { onAddWidget(widget) }
                    )
                }
            }
        }
    }
}

// ---- Widgets ----

@Composable
private fun StreakWidget(state: HomeUiState, onOpenJournal: () -> Unit) {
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
private fun LearningOverviewWidget(state: HomeUiState) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        MEJSectionTitle(text = stringResource(R.string.home_widget_overview))
        Spacer(Modifier.height(Spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            MEJStatCard(
                label = stringResource(R.string.stat_entries),
                value = state.entryCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MEJStatCard(
                label = stringResource(R.string.stat_vocabulary),
                value = state.vocabularyCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(Spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            MEJStatCard(
                label = stringResource(R.string.stat_facts),
                value = state.factCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MEJStatCard(
                label = stringResource(R.string.stat_sessions_week),
                value = state.sessionsThisWeek.toString(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(Spacing.md))
        Text(
            stringResource(R.string.home_overview_summary, state.newEntriesThisWeek, state.minutesThisWeek),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DidYouKnowWidget(fact: Entry?, actions: HomeActions) {
    val fact = fact
    if (fact == null) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            MEJEmptyState(
                title = stringResource(R.string.home_fact_empty_title),
                message = stringResource(R.string.home_fact_empty_message)
            )
            Spacer(Modifier.height(Spacing.md))
            MEJButton(
                text = stringResource(R.string.home_fact_add),
                onClick = { actions.onOpenAddEditor(EntryType.FACT) },
                variant = MEJButtonVariant.TONAL
            )
        }
        return
    }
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
                stringResource(R.string.home_widget_did_you_know),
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
            ) { currentFact -> FactBody(currentFact) }
        } else {
            FactBody(fact)
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { actions.onOpenEntry(fact.id) }) {
                Text(stringResource(R.string.home_fact_open))
            }
            TextButton(onClick = actions.onNextFact) {
                Text(stringResource(R.string.action_next))
            }
        }
    }
}

@Composable
private fun FactBody(fact: Entry) {
    Column {
        Text(fact.title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(Spacing.xs))
        val body = fact.notes ?: fact.title
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecentlyAddedWidget(
    state: HomeUiState,
    actions: HomeActions,
    editMode: Boolean
) {
    Column {
        MEJSectionTitle(
            text = stringResource(R.string.home_widget_recently_added),
            trailing = {
                TextButton(onClick = actions.onOpenLibrary) {
                    Text(stringResource(R.string.action_see_all))
                }
            }
        )
        if (editMode) {
            Spacer(Modifier.height(Spacing.xs))
            WidgetSettingRow(label = stringResource(R.string.home_recent_limit)) {
                DashboardConfig.RECENT_LIMIT_CHOICES.forEach { limit ->
                    MEJChip(
                        text = limit.toString(),
                        selected = limit == state.config.recentlyAddedLimit,
                        onClick = { actions.onSetRecentLimit(limit) }
                    )
                }
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        if (state.recentEntries.isEmpty()) {
            MEJEmptyState(
                title = stringResource(R.string.home_empty_title),
                message = stringResource(R.string.home_empty_message)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                state.recentEntries.forEach { entry ->
                    EntryListItem(
                        entry = entry,
                        onClick = { actions.onOpenEntry(entry.id) },
                        dateTimestamp = entry.createdAt
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickAccessWidget(state: HomeUiState, actions: HomeActions) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        MEJSectionTitle(text = stringResource(R.string.home_widget_quick_access))
        Spacer(Modifier.height(Spacing.md))
        Text(
            stringResource(R.string.home_quick_categories),
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(Modifier.height(Spacing.sm))
        if (state.topCategories.isEmpty()) {
            Text(
                stringResource(R.string.home_quick_no_categories),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                state.topCategories.forEach { category ->
                    MEJChip(
                        text = category.name,
                        onClick = { actions.onOpenCategory(category.id) }
                    )
                }
            }
        }
        Spacer(Modifier.height(Spacing.lg))
        Text(
            stringResource(R.string.home_quick_explore),
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(Modifier.height(Spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            QuickActionCard(
                title = stringResource(R.string.home_action_add_word),
                icon = Icons.Rounded.Create,
                onClick = { actions.onOpenAddEditor(EntryType.VOCABULARY) },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                title = stringResource(R.string.home_action_search),
                icon = Icons.Rounded.Search,
                onClick = actions.onOpenSearch,
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                title = stringResource(R.string.home_action_record),
                icon = Icons.Rounded.DateRange,
                onClick = actions.onOpenJournal,
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                title = stringResource(R.string.nav_insights),
                iconRes = R.drawable.ic_nav_insights,
                onClick = actions.onOpenInsights,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ContinueExploringWidget(state: HomeUiState, actions: HomeActions) {
    if (state.recentlyViewed.isEmpty() && state.bookmarkedEntries.isEmpty()) {
        MEJEmptyState(
            title = stringResource(R.string.home_continue_empty_title),
            message = stringResource(R.string.home_continue_empty_message)
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        if (state.recentlyViewed.isNotEmpty()) {
            MEJSectionTitle(text = stringResource(R.string.home_continue_recent))
            state.recentlyViewed.forEach { entry ->
                EntryListItem(
                    entry = entry,
                    onClick = { actions.onOpenEntry(entry.id) }
                )
            }
        }
        if (state.bookmarkedEntries.isNotEmpty()) {
            MEJSectionTitle(text = stringResource(R.string.home_continue_bookmarks))
            state.bookmarkedEntries.forEach { entry ->
                EntryListItem(
                    entry = entry,
                    onClick = { actions.onOpenEntry(entry.id) }
                )
            }
        }
    }
}

@Composable
private fun ActivityCalendarWidget(
    state: HomeUiState,
    actions: HomeActions,
    editMode: Boolean
) {
    MEJCard(modifier = Modifier.fillMaxWidth()) {
        MEJSectionTitle(
            text = stringResource(R.string.home_widget_activity_calendar),
            trailing = {
                TextButton(onClick = actions.onOpenInsights) {
                    Text(stringResource(R.string.home_activity_view))
                }
            }
        )
        if (editMode) {
            Spacer(Modifier.height(Spacing.xs))
            WidgetSettingRow(label = stringResource(R.string.home_calendar_range)) {
                MEJChip(
                    text = stringResource(R.string.home_calendar_month),
                    selected = state.config.activityCalendarMode == ActivityCalendarMode.MONTH,
                    onClick = { actions.onSetCalendarMode(ActivityCalendarMode.MONTH) }
                )
                MEJChip(
                    text = stringResource(R.string.home_calendar_12_weeks),
                    selected = state.config.activityCalendarMode == ActivityCalendarMode.TWELVE_WEEKS,
                    onClick = { actions.onSetCalendarMode(ActivityCalendarMode.TWELVE_WEEKS) }
                )
            }
        }
        Spacer(Modifier.height(Spacing.md))
        if (state.activeDays.isEmpty()) {
            MEJEmptyState(
                title = stringResource(R.string.home_calendar_empty_title),
                message = stringResource(R.string.home_calendar_empty_message)
            )
        } else {
            if (state.config.activityCalendarMode == ActivityCalendarMode.MONTH) {
                MonthGrid(activeDays = state.activeDays)
            } else {
                TwelveWeekStrip(activeDays = state.activeDays)
            }
        }
    }
}

@Composable
private fun WidgetSettingRow(label: String, content: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        content()
    }
}

// ---- Activity calendar renders ----

/** Compact month grid: weekday headers, one cell per day, active days filled. */
@Composable
private fun MonthGrid(activeDays: Set<LocalDate>) {
    val today = remember { RelativeDates.today() }
    val month = remember { YearMonth.from(today) }
    val leadingBlanks = month.atDay(1).dayOfWeek.value - 1 // Monday-first grid

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(Modifier.fillMaxWidth()) {
            DayOfWeek.entries.forEach { dayOfWeek ->
                Text(
                    dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        val cells: List<LocalDate?> =
            List(leadingBlanks) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (day != null) {
                            MonthCell(
                                day = day,
                                isToday = day == today,
                                isActive = day in activeDays
                            )
                        }
                    }
                }
                repeat(7 - week.size) {
                    Box(Modifier.weight(1f))
                }
            }
        }
    }
    Spacer(Modifier.height(Spacing.sm))
    ActiveDaysSummary(
        activeCount = activeDays.count { YearMonth.from(it) == month },
        rangeLabel = RelativeDates.monthTitle(month)
    )
}

@Composable
private fun MonthCell(day: LocalDate, isToday: Boolean, isActive: Boolean) {
    val activeContainer = MaterialTheme.colorScheme.primaryContainer
    val borderColor = MaterialTheme.colorScheme.primary
    Box(contentAlignment = Alignment.Center) {
        Surface(
            shape = CircleShape,
            color = if (isActive) activeContainer else androidx.compose.ui.graphics.Color.Transparent,
            border = if (isToday) BorderStroke(1.dp, borderColor) else null,
            modifier = Modifier.size(30.dp)
        ) { Box(Modifier.fillMaxSize()) }
        Text(
            day.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = when {
                isActive -> MaterialTheme.colorScheme.onPrimaryContainer
                isToday -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

/** Heatmap strip of the last twelve weeks; each column is one week. */
@Composable
private fun TwelveWeekStrip(activeDays: Set<LocalDate>) {
    val today = remember { RelativeDates.today() }
    val endOfWeek = today.plusDays((DayOfWeek.SUNDAY.value - today.dayOfWeek.value).toLong())
    val weeks = (11 downTo 0).map { weekIndex ->
        val weekStart = endOfWeek.minusDays(weekIndex * 7L + 6)
        (0 until 7).map { weekStart.plusDays(it.toLong()) }
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        weeks.forEach { week ->
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                week.forEach { day ->
                    val active = day in activeDays && !day.isAfter(today)
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    ) { Box(Modifier.fillMaxSize()) }
                }
            }
        }
    }
    Spacer(Modifier.height(Spacing.sm))
    ActiveDaysSummary(
        activeCount = activeDays.count { !it.isAfter(today) && it.isAfter(today.minusDays(84)) },
        rangeLabel = stringResource(R.string.home_calendar_12_weeks)
    )
}

@Composable
private fun ActiveDaysSummary(activeCount: Int, rangeLabel: String) {
    Text(
        stringResource(R.string.home_calendar_active_days, activeCount) + " \u00B7 " + rangeLabel,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// ---- Shared bits ----

@Composable
private fun QuickActionCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: Int? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    if (icon != null) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(IconSize.sm))
                    } else if (iconRes != null) {
                        Icon(
                            painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(IconSize.sm)
                        )
                    }
                }
            }
            Spacer(Modifier.height(Spacing.md))
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Widget display names, used by the edit controls and add-widget chips. */
private fun HomeWidget.labelRes(): Int = when (this) {
    HomeWidget.STREAK -> R.string.home_widget_streak
    HomeWidget.LEARNING_OVERVIEW -> R.string.home_widget_overview
    HomeWidget.DID_YOU_KNOW -> R.string.home_widget_did_you_know
    HomeWidget.RECENTLY_ADDED -> R.string.home_widget_recently_added
    HomeWidget.QUICK_ACCESS -> R.string.home_widget_quick_access
    HomeWidget.CONTINUE_EXPLORING -> R.string.home_widget_continue_exploring
    HomeWidget.ACTIVITY_CALENDAR -> R.string.home_widget_activity_calendar
}
