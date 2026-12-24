package com.myenglishjourney.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The dashboard layout survives a DataStore round-trip through plain strings.
 * These tests pin the encode/decode contract the preferences store relies on.
 */
class DashboardConfigTest {

    @Test
    fun `widget list round-trips through its string encoding`() {
        val widgets = listOf(
            HomeWidget.DID_YOU_KNOW,
            HomeWidget.STREAK,
            HomeWidget.ACTIVITY_CALENDAR
        )

        val encoded = DashboardConfig.encodeWidgets(widgets)
        assertEquals("DID_YOU_KNOW,STREAK,ACTIVITY_CALENDAR", encoded)
        assertEquals(widgets, DashboardConfig.decodeWidgets(encoded))
    }

    @Test
    fun `decode skips unknown names and keeps order`() {
        val decoded = DashboardConfig.decodeWidgets("STREAK, future_widget ,Recently_Added")

        assertEquals(listOf(HomeWidget.STREAK, HomeWidget.RECENTLY_ADDED), decoded)
    }

    @Test
    fun `decode removes duplicates`() {
        val decoded = DashboardConfig.decodeWidgets("STREAK,STREAK,QUICK_ACCESS")

        assertEquals(listOf(HomeWidget.STREAK, HomeWidget.QUICK_ACCESS), decoded)
    }

    @Test
    fun `decode falls back to the default order for null blank or fully unknown input`() {
        assertEquals(DashboardConfig.DEFAULT_WIDGETS, DashboardConfig.decodeWidgets(null))
        assertEquals(DashboardConfig.DEFAULT_WIDGETS, DashboardConfig.decodeWidgets("  "))
        assertEquals(DashboardConfig.DEFAULT_WIDGETS, DashboardConfig.decodeWidgets("nope"))
    }

    @Test
    fun `recent limit is coerced into the offered choices`() {
        assertEquals(3, DashboardConfig.sanitizeRecentLimit(3))
        assertEquals(5, DashboardConfig.sanitizeRecentLimit(99))
        assertEquals(5, DashboardConfig.sanitizeRecentLimit(null))
        assertEquals(8, DashboardConfig.sanitizeRecentLimit(8))
    }

    @Test
    fun `default config lists every widget exactly once`() {
        assertEquals(HomeWidget.entries.size, DashboardConfig.DEFAULT_WIDGETS.size)
        assertTrue(DashboardConfig.DEFAULT_WIDGETS.containsAll(HomeWidget.entries))
        assertTrue(DashboardConfig.RECENT_LIMIT_CHOICES.contains(DashboardConfig.DEFAULT_RECENT_LIMIT))
    }
}
