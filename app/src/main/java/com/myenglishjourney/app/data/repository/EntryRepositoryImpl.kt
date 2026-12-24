package com.myenglishjourney.app.data.repository

import com.myenglishjourney.app.core.util.AppResult
import com.myenglishjourney.app.core.util.runCatchingResult
import com.myenglishjourney.app.data.local.db.dao.EntryDao
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryRelationEntity
import com.myenglishjourney.app.data.mapper.toDomain
import com.myenglishjourney.app.data.mapper.toEntity
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.EntryRelation
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.RelationKind
import com.myenglishjourney.app.domain.model.ReviewStatus
import com.myenglishjourney.app.domain.model.VocabularyDetails
import com.myenglishjourney.app.domain.repository.EntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EntryRepositoryImpl(
    private val entryDao: EntryDao
) : EntryRepository {

    override fun observeRecentEntries(limit: Int): Flow<List<Entry>> =
        entryDao.observeRecentEntries(limit).map { list -> list.map { it.toDomain() } }

    override fun observeEntriesInCategory(categoryId: Long): Flow<List<Entry>> =
        entryDao.observeEntriesInCategory(categoryId).map { list -> list.map { it.toDomain() } }

    override fun observeEntriesWithTag(tagId: Long): Flow<List<Entry>> =
        entryDao.observeEntriesWithTag(tagId).map { list -> list.map { it.toDomain() } }

    override fun observeEntriesForSession(sessionId: Long): Flow<List<Entry>> =
        entryDao.observeEntriesForSession(sessionId).map { list -> list.map { it.toDomain() } }

    override fun observeFavoriteEntries(): Flow<List<Entry>> =
        entryDao.observeFavoriteEntries().map { list -> list.map { it.toDomain() } }

    override fun observeBookmarkedEntries(): Flow<List<Entry>> =
        entryDao.observeBookmarkedEntries().map { list -> list.map { it.toDomain() } }

    override fun observeEntriesByType(type: EntryType, limit: Int): Flow<List<Entry>> =
        entryDao.observeEntriesByType(type, limit).map { list -> list.map { it.toDomain() } }

    override fun observeRecentlyViewed(limit: Int): Flow<List<Entry>> =
        entryDao.observeRecentlyViewed(limit).map { list -> list.map { it.toDomain() } }

    override fun observeEntryCount(): Flow<Int> = entryDao.observeEntryCount()

    override fun observeBookmarkCount(): Flow<Int> = entryDao.observeBookmarkCount()

    override fun observeTypeCounts(): Flow<Map<EntryType, Int>> =
        entryDao.observeTypeCounts().map { list -> list.associate { it.entryType to it.count } }

    override fun observeEntryTimestampsSince(since: Long): Flow<List<Long>> =
        entryDao.observeEntryTimestampsSince(since)

    override fun observeReviewStatusCounts(): Flow<Map<ReviewStatus, Int>> =
        entryDao.observeReviewStatusCounts().map { list -> list.associate { it.status to it.count } }

    override fun searchEntries(query: String): Flow<List<Entry>> =
        entryDao.searchEntries(escapeLike(query)).map { list -> list.map { it.toDomain() } }

    override fun observeEntry(id: Long): Flow<Entry?> =
        entryDao.observeEntryWithDetails(id).map { it?.toDomain() }

    override fun observeRelations(entryId: Long): Flow<List<EntryRelation>> =
        entryDao.observeRelations(entryId).map { list -> list.map { it.toDomain() } }

    override suspend fun createEntry(
        title: String,
        type: EntryType,
        categoryId: Long?,
        notes: String?,
        tagIds: List<Long>,
        vocabulary: VocabularyDetails?
    ): AppResult<Long> = runCatchingResult {
        val now = System.currentTimeMillis()
        entryDao.insertEntryWithRelations(
            entry = EntryEntity(
                title = title,
                entryType = type,
                categoryId = categoryId,
                notes = notes,
                createdAt = now,
                updatedAt = now
            ),
            tagIds = tagIds,
            vocabulary = vocabulary?.toEntity(entryId = 0L)
        )
    }

    override suspend fun updateEntry(entry: Entry): AppResult<Unit> = runCatchingResult {
        entryDao.updateEntryFull(
            id = entry.id,
            title = entry.title,
            type = entry.type,
            categoryId = entry.categoryId,
            notes = entry.notes,
            sourceUrl = entry.sourceUrl,
            isFavorite = entry.isFavorite,
            updatedAt = System.currentTimeMillis(),
            vocabulary = entry.vocabulary?.toEntity(entry.id)
        )
        Unit
    }

    override suspend fun setFavorite(entryId: Long, favorite: Boolean): AppResult<Unit> = runCatchingResult {
        entryDao.setFavorite(entryId, favorite, System.currentTimeMillis())
    }

    override suspend fun setBookmarked(entryId: Long, bookmarked: Boolean): AppResult<Unit> = runCatchingResult {
        entryDao.setBookmarked(entryId, bookmarked, System.currentTimeMillis())
    }

    override suspend fun setReviewStatus(entryId: Long, status: ReviewStatus): AppResult<Unit> = runCatchingResult {
        entryDao.setReviewStatus(entryId, status, System.currentTimeMillis())
    }

    override suspend fun markViewed(entryId: Long): AppResult<Unit> = runCatchingResult {
        entryDao.markViewed(entryId, System.currentTimeMillis())
    }

    override suspend fun deleteEntry(entryId: Long): AppResult<Unit> = runCatchingResult {
        entryDao.deleteEntry(entryId)
    }

    override suspend fun addRelation(fromEntryId: Long, toEntryId: Long, kind: RelationKind): AppResult<Unit> =
        runCatchingResult {
            // IGNORE: inserting a duplicate relation is treated as a no-op.
            entryDao.insertRelation(
                EntryRelationEntity(
                    fromEntryId = fromEntryId,
                    toEntryId = toEntryId,
                    kind = kind,
                    createdAt = System.currentTimeMillis()
                )
            )
            Unit
        }

    override suspend fun removeRelation(relationId: Long): AppResult<Unit> = runCatchingResult {
        entryDao.deleteRelation(relationId)
    }

    private fun escapeLike(raw: String): String = raw.trim()
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")
}
