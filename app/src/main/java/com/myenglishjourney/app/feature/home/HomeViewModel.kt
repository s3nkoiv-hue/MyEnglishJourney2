package com.myenglishjourney.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myenglishjourney.app.core.util.RelativeDates
import com.myenglishjourney.app.data.preferences.UserPreferencesStore
import com.myenglishjourney.app.domain.model.ActivityCalendarMode
import com.myenglishjourney.app.domain.model.Category
import com.myenglishjourney.app.domain.model.DashboardConfig
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.HomeWidget
import com.myenglishjourney.app.domain.model.LearningSession
import com.myenglishjourney.app.domain.repository.EntryRepository
import com.myenglishjourney.app.domain.repository.LearningSessionRepository
import com.myenglishjourney.app.domain.repository.TaxonomyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

private const val RECENT_ENTRIES_POOL = 100
private const val FACTS_POOL = 100
private const val RECENTLY_VIEWED_COUNT = 3
private const val BOOKMARKS_COUNT = 3
private const val QUICK_CATEGORY_COUNT = 4
private const val SESSIONS_POOL = 200
/** Window covered by the Activity Calendar (12 weeks needs ~84 days). */
private const val ACTIVITY_LOOKBACK_DAYS = 120L
private const val DAY_MS = 24L * 60L * 60L * 1000L
private const val WEEK_DAYS = 7L

/**
 * Dashboard state. Every figure is derived from the local database through
 * repository flows; [config] mirrors the persisted widget layout.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val config: DashboardConfig = DashboardConfig(),
    // Streak widget
    val streakDays: Int = 0,
    val minutesToday: Int = 0,
    val minutesThisWeek: Int = 0,
    val newEntriesThisWeek: Int = 0,
    // Learning overview widget
    val entryCount: Int = 0,
    val vocabularyCount: Int = 0,
    val factCount: Int = 0,
    val sessionsThisWeek: Int = 0,
    // Did-you-know widget
    val fact: Entry? = null,
    // Recently-added widget
    val recentEntries: List<Entry> = emptyList(),
    // Quick-access widget
    val topCategories: List<Category> = emptyList(),
    // Continue-exploring widget
    val recentlyViewed: List<Entry> = emptyList(),
    val bookmarkedEntries: List<Entry> = emptyList(),
    // Activity-calendar widget
    val activeDays: Set<LocalDate> = emptySet()
)

/** Intermediate grouping so the final combine stays at five flows. */
private data class CoreData(
    val recent: List<Entry>,
    val entryCount: Int,
    val typeCounts: Map<EntryType, Int>,
    val sessions: List<LearningSession>
)

private data class ExploreData(
    val recentlyViewed: List<Entry>,
    val bookmarked: List<Entry>
)

private data class ActivityData(
    val entryTimestamps: List<Long>,
    val sessionTimestamps: List<Long>
)

private data class QuickAccessData(
    val categories: List<Category>,
    val categoryCounts: Map<Long, Int>
)

private data class ContentData(
    val core: CoreData,
    val explore: ExploreData,
    val activity: ActivityData,
    val quick: QuickAccessData,
    val facts: List<Entry>
)

/**
 * Home dashboard ViewModel. Observes every data source the widgets need and
 * owns the persisted dashboard layout: adding, removing and reordering
 * widgets writes straight to DataStore, and the preferences flow feeds the
 * change back into the UI.
 */
class HomeViewModel(
    private val entryRepository: EntryRepository,
    private val taxonomyRepository: TaxonomyRepository,
    private val learningSessionRepository: LearningSessionRepository,
    private val userPreferencesStore: UserPreferencesStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Id of the fact currently shown; null until facts load (or none exist). */
    private val factId = MutableStateFlow<Long?>(null)

    private var latestFacts: List<Entry> = emptyList()
    private var latestConfig: DashboardConfig = DashboardConfig()

    init {
        val lookbackStart = System.currentTimeMillis() - ACTIVITY_LOOKBACK_DAYS * DAY_MS

        val coreFlow = combine(
            entryRepository.observeRecentEntries(limit = RECENT_ENTRIES_POOL),
            entryRepository.observeEntryCount(),
            entryRepository.observeTypeCounts(),
            learningSessionRepository.observeRecentSessions(limit = SESSIONS_POOL)
        ) { recent, entryCount, typeCounts, sessions ->
            CoreData(recent, entryCount, typeCounts, sessions)
        }

        val exploreFlow = combine(
            entryRepository.observeRecentlyViewed(limit = RECENTLY_VIEWED_COUNT),
            entryRepository.observeBookmarkedEntries()
        ) { recentlyViewed, bookmarked ->
            ExploreData(recentlyViewed, bookmarked.take(BOOKMARKS_COUNT))
        }

        val activityFlow = combine(
            entryRepository.observeEntryTimestampsSince(lookbackStart),
            learningSessionRepository.observeSessionTimestampsSince(lookbackStart)
        ) { entryTimestamps, sessionTimestamps ->
            ActivityData(entryTimestamps, sessionTimestamps)
        }

        val quickFlow = combine(
            taxonomyRepository.observeCategories(),
            taxonomyRepository.observeCategoryCounts()
        ) { categories, categoryCounts ->
            QuickAccessData(categories, categoryCounts)
        }

        val contentFlow = combine(
            coreFlow,
            exploreFlow,
            activityFlow,
            quickFlow,
            entryRepository.observeEntriesByType(EntryType.FACT, limit = FACTS_POOL)
        ) { core, explore, activity, quick, facts ->
            ContentData(core, explore, activity, quick, facts)
        }

        viewModelScope.launch {
            try {
                combine(
                    contentFlow,
                    userPreferencesStore.preferences,
                    factId
                ) { content, preferences, currentFactId ->
                    Triple(content, preferences.dashboardConfig, currentFactId)
                }.collect { (content, config, currentFactId) ->
                    latestFacts = content.facts
                    latestConfig = config
                    // Resolve a stable fact id: keep the current one when valid,
                    // otherwise pick a random fact (initial load, fact deleted).
                    val resolvedId = when {
                        content.facts.isEmpty() -> null
                        currentFactId != null && content.facts.any { it.id == currentFactId } ->
                            currentFactId
                        else -> content.facts[Random.nextInt(content.facts.size)].id
                    }
                    if (resolvedId != currentFactId) factId.value = resolvedId
                    _uiState.value = buildState(content, config, resolvedId)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unexpected error"
                )
            }
        }
    }

    // ---- Widget customization (persisted) ----

    fun addWidget(widget: HomeWidget) {
        if (latestConfig.widgets.contains(widget)) return
        persistWidgets(latestConfig.widgets + widget)
    }

    fun removeWidget(widget: HomeWidget) {
        persistWidgets(latestConfig.widgets - widget)
    }

    fun moveWidgetUp(widget: HomeWidget) = moveWidget(widget, -1)

    fun moveWidgetDown(widget: HomeWidget) = moveWidget(widget, +1)

    fun setRecentlyAddedLimit(limit: Int) {
        viewModelScope.launch { userPreferencesStore.setRecentlyAddedLimit(limit) }
    }

    fun setActivityCalendarMode(mode: ActivityCalendarMode) {
        viewModelScope.launch { userPreferencesStore.setActivityCalendarMode(mode) }
    }

    // ---- Did you know ----

    /** Picks another random fact, different from the one currently shown. */
    fun nextFact() {
        val currentId = factId.value
        val candidates = latestFacts.filter { it.id != currentId }
        if (candidates.isEmpty()) return
        factId.value = candidates[Random.nextInt(candidates.size)].id
    }

    // ---- Internals ----

    private fun moveWidget(widget: HomeWidget, direction: Int) {
        val widgets = latestConfig.widgets
        val index = widgets.indexOf(widget)
        if (index == -1) return
        val target = index + direction
        if (target < 0 || target >= widgets.size) return
        val reordered = widgets.toMutableList().apply {
            set(index, widgets[target])
            set(target, widget)
        }
        persistWidgets(reordered)
    }

    private fun persistWidgets(widgets: List<HomeWidget>) {
        viewModelScope.launch { userPreferencesStore.setDashboardWidgets(widgets) }
    }

    private fun buildState(
        content: ContentData,
        config: DashboardConfig,
        currentFactId: Long?
    ): HomeUiState {
        val today = RelativeDates.today()
        val weekStart = today.minusDays(WEEK_DAYS - 1)

        val activeDays = buildSet {
            content.activity.entryTimestamps.forEach { add(RelativeDates.toLocalDate(it)) }
            content.activity.sessionTimestamps.forEach { add(RelativeDates.toLocalDate(it)) }
        }

        val sessionsThisWeek = content.core.sessions
            .filter { RelativeDates.toLocalDate(it.startedAt) >= weekStart }
        val minutesThisWeek = sessionsThisWeek.sumOf { it.durationMinutes ?: 0 }
        val minutesToday = content.core.sessions
            .filter { RelativeDates.toLocalDate(it.startedAt) == today }
            .sumOf { it.durationMinutes ?: 0 }

        val topCategories = content.quick.categories
            .map { it to (content.quick.categoryCounts[it.id] ?: 0) }
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<Category, Int>> { it.second }.thenBy { it.first.name })
            .take(QUICK_CATEGORY_COUNT)
            .map { it.first }

        return HomeUiState(
            isLoading = false,
            config = config,
            streakDays = streakDaysFrom(activeDays, today),
            minutesToday = minutesToday,
            minutesThisWeek = minutesThisWeek,
            newEntriesThisWeek = content.core.recent.count {
                RelativeDates.toLocalDate(it.createdAt) >= weekStart
            },
            entryCount = content.core.entryCount,
            vocabularyCount = content.core.typeCounts[EntryType.VOCABULARY] ?: 0,
            factCount = content.core.typeCounts[EntryType.FACT] ?: 0,
            sessionsThisWeek = sessionsThisWeek.size,
            fact = currentFactId?.let { id -> content.facts.firstOrNull { it.id == id } },
            recentEntries = content.core.recent.take(config.recentlyAddedLimit),
            topCategories = topCategories,
            recentlyViewed = content.explore.recentlyViewed,
            bookmarkedEntries = content.explore.bookmarked,
            activeDays = activeDays
        )
    }

    /**
     * Consecutive active days ending today (or yesterday, so a streak that is
     * still alive keeps counting). An active day = at least one new entry or
     * one recorded session.
     */
    private fun streakDaysFrom(activeDays: Set<LocalDate>, today: LocalDate): Int {
        var cursor = today
        if (cursor !in activeDays) cursor = cursor.minusDays(1)
        var streak = 0
        while (cursor in activeDays) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
