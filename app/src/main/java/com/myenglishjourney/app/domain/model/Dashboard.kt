package com.myenglishjourney.app.domain.model

/**
 * The Home dashboard is a user-configurable stack of widgets. The welcome
 * header is always present; everything below it can be added, removed and
 * reordered. [HomeWidget] entries are persisted by name (see [encodeWidgets]).
 */
enum class HomeWidget {
    STREAK,
    LEARNING_OVERVIEW,
    DID_YOU_KNOW,
    RECENTLY_ADDED,
    QUICK_ACCESS,
    CONTINUE_EXPLORING,
    ACTIVITY_CALENDAR;

    companion object {
        /** Case-insensitive lookup used when reading persisted names. */
        fun fromName(raw: String): HomeWidget? = entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }
}

/** Display mode of the Activity Calendar widget. */
enum class ActivityCalendarMode { MONTH, TWELVE_WEEKS }

/**
 * Persisted dashboard layout: which widgets are visible, in which order, and
 * their display options. Stored in DataStore as plain strings/ints.
 */
data class DashboardConfig(
    val widgets: List<HomeWidget> = DEFAULT_WIDGETS,
    /** How many entries the Recently Added widget shows. */
    val recentlyAddedLimit: Int = DEFAULT_RECENT_LIMIT,
    val activityCalendarMode: ActivityCalendarMode = ActivityCalendarMode.MONTH
) {
    companion object {
        val DEFAULT_WIDGETS: List<HomeWidget> = listOf(
            HomeWidget.STREAK,
            HomeWidget.LEARNING_OVERVIEW,
            HomeWidget.DID_YOU_KNOW,
            HomeWidget.RECENTLY_ADDED,
            HomeWidget.QUICK_ACCESS,
            HomeWidget.CONTINUE_EXPLORING,
            HomeWidget.ACTIVITY_CALENDAR
        )
        const val DEFAULT_RECENT_LIMIT = 5
        val RECENT_LIMIT_CHOICES = listOf(3, 5, 8)

        /** Serializes a widget order to "STREAK,RECENTLY_ADDED,...". */
        fun encodeWidgets(widgets: List<HomeWidget>): String =
            widgets.joinToString(",") { it.name }

        /**
         * Inverse of [encodeWidgets]. Unknown names are skipped and duplicates
         * removed, so a hand-edited or partially outdated value degrades to a
         * valid layout instead of crashing. An empty result falls back to the
         * default order.
         */
        fun decodeWidgets(raw: String?): List<HomeWidget> {
            if (raw.isNullOrBlank()) return DEFAULT_WIDGETS
            val decoded = raw.split(',')
                .mapNotNull { HomeWidget.fromName(it.trim()) }
                .distinct()
            return decoded.ifEmpty { DEFAULT_WIDGETS }
        }

        /** Coerces any persisted limit into the offered choices. */
        fun sanitizeRecentLimit(raw: Int?): Int =
            RECENT_LIMIT_CHOICES.firstOrNull { it == raw } ?: DEFAULT_RECENT_LIMIT
    }
}
