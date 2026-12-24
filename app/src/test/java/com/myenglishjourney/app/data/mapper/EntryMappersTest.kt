package com.myenglishjourney.app.data.mapper

import com.myenglishjourney.app.data.local.db.entity.BookmarkEntity
import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryVocabularyEntity
import com.myenglishjourney.app.data.local.db.entity.ReviewStatusEntity
import com.myenglishjourney.app.data.local.db.entity.TagEntity
import com.myenglishjourney.app.data.local.db.relation.EntryOverview
import com.myenglishjourney.app.data.local.db.relation.EntryWithDetails
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.ReviewStatus
import com.myenglishjourney.app.domain.model.VocabularyDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EntryMappersTest {

    private val entryEntity = EntryEntity(
        id = 7L,
        title = "Serendipity",
        entryType = EntryType.VOCABULARY,
        categoryId = 2L,
        notes = null,
        sourceUrl = null,
        isFavorite = true,
        createdAt = 100L,
        updatedAt = 200L
    )

    @Test
    fun `vocabulary synonyms comma string maps to trimmed list`() {
        val entity = EntryVocabularyEntity(
            entryId = 1L,
            word = "serendipity",
            synonyms = "lucky chance, fluke , happy accident"
        )

        val domain = entity.toDomain()

        assertEquals(listOf("lucky chance", "fluke", "happy accident"), domain.synonyms)
    }

    @Test
    fun `vocabulary synonyms null maps to empty list`() {
        val entity = EntryVocabularyEntity(entryId = 1L, word = "test", synonyms = null)

        assertEquals(emptyList<String>(), entity.toDomain().synonyms)
    }

    @Test
    fun `vocabulary domain maps back to entity joining synonyms`() {
        val domain = VocabularyDetails(
            word = "serendipity",
            phonetic = "/s/",
            partOfSpeech = "noun",
            definition = "A happy accident.",
            example = "It was serendipity.",
            synonyms = listOf("fluke", "windfall")
        )

        val entity = domain.toEntity(entryId = 5L)

        assertEquals(5L, entity.entryId)
        assertEquals("fluke, windfall", entity.synonyms)
    }

    @Test
    fun `entry overview maps with category name`() {
        val overview = EntryOverview(
            entry = entryEntity,
            category = CategoryEntity(
                id = 2L,
                name = "Vocabulary",
                sortOrder = 0,
                createdAt = 1L,
                updatedAt = 1L
            )
        )

        val domain = overview.toDomain()

        assertEquals(7L, domain.id)
        assertEquals("Vocabulary", domain.categoryName)
        assertTrue(domain.isFavorite)
        assertEquals(EntryType.VOCABULARY, domain.type)
    }

    @Test
    fun `entry overview maps lastViewedAt for continue exploring`() {
        val viewed = entryEntity.copy(lastViewedAt = 900L)
        val overview = EntryOverview(entry = viewed, category = null)

        assertEquals(900L, overview.toDomain().lastViewedAt)
        assertNull(EntryOverview(entry = entryEntity, category = null).toDomain().lastViewedAt)
    }

    @Test
    fun `entry with details maps tags, bookmark and review status`() {
        val details = EntryWithDetails(
            entry = entryEntity,
            category = null,
            vocabulary = EntryVocabularyEntity(entryId = 7L, word = "serendipity", synonyms = "fluke"),
            fieldValues = emptyList(),
            tags = listOf(TagEntity(id = 3L, name = "etymology", createdAt = 1L)),
            bookmark = BookmarkEntity(entryId = 7L, createdAt = 300L),
            reviewStatus = ReviewStatusEntity(
                entryId = 7L,
                status = ReviewStatus.LEARNING,
                reviewCount = 2,
                lastReviewedAt = 250L
            )
        )

        val domain = details.toDomain()

        assertTrue(domain.isBookmarked)
        assertEquals(ReviewStatus.LEARNING, domain.reviewStatus)
        assertEquals(1, domain.tags.size)
        assertEquals("etymology", domain.tags.first().name)
        assertEquals(1, domain.vocabulary?.synonyms?.size)
        assertNull(domain.categoryName)
    }
}
