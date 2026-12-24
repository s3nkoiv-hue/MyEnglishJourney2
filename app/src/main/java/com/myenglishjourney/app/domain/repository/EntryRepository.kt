package com.myenglishjourney.app.domain.repository

import com.myenglishjourney.app.core.util.AppResult
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.EntryRelation
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.RelationKind
import com.myenglishjourney.app.domain.model.ReviewStatus
import com.myenglishjourney.app.domain.model.VocabularyDetails
import kotlinx.coroutines.flow.Flow

interface EntryRepository {
    fun observeRecentEntries(limit: Int = 10): Flow<List<Entry>>
    fun observeEntriesInCategory(categoryId: Long): Flow<List<Entry>>
    fun observeEntriesWithTag(tagId: Long): Flow<List<Entry>>
    fun observeEntriesForSession(sessionId: Long): Flow<List<Entry>>
    fun observeFavoriteEntries(): Flow<List<Entry>>
    fun observeBookmarkedEntries(): Flow<List<Entry>>
    fun observeEntriesByType(type: EntryType, limit: Int = 20): Flow<List<Entry>>
    fun observeRecentlyViewed(limit: Int = 10): Flow<List<Entry>>
    fun observeEntryCount(): Flow<Int>
    fun observeBookmarkCount(): Flow<Int>
    fun observeTypeCounts(): Flow<Map<EntryType, Int>>
    fun observeEntryTimestampsSince(since: Long): Flow<List<Long>>
    fun observeReviewStatusCounts(): Flow<Map<ReviewStatus, Int>>
    fun searchEntries(query: String): Flow<List<Entry>>
    fun observeEntry(id: Long): Flow<Entry?>
    fun observeRelations(entryId: Long): Flow<List<EntryRelation>>

    suspend fun createEntry(
        title: String,
        type: EntryType,
        categoryId: Long?,
        notes: String?,
        tagIds: List<Long>,
        vocabulary: VocabularyDetails?
    ): AppResult<Long>

    suspend fun updateEntry(entry: Entry): AppResult<Unit>
    suspend fun setFavorite(entryId: Long, favorite: Boolean): AppResult<Unit>
    suspend fun setBookmarked(entryId: Long, bookmarked: Boolean): AppResult<Unit>
    suspend fun setReviewStatus(entryId: Long, status: ReviewStatus): AppResult<Unit>
    suspend fun markViewed(entryId: Long): AppResult<Unit>
    suspend fun deleteEntry(entryId: Long): AppResult<Unit>
    suspend fun addRelation(fromEntryId: Long, toEntryId: Long, kind: RelationKind): AppResult<Unit>
    suspend fun removeRelation(relationId: Long): AppResult<Unit>
}
