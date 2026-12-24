package com.myenglishjourney.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.myenglishjourney.app.data.local.db.entity.BookmarkEntity
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryRelationEntity
import com.myenglishjourney.app.data.local.db.entity.EntryTagCrossRef
import com.myenglishjourney.app.data.local.db.entity.EntryVocabularyEntity
import com.myenglishjourney.app.data.local.db.entity.ReviewStatusEntity
import com.myenglishjourney.app.data.local.db.relation.EntryOverview
import com.myenglishjourney.app.data.local.db.relation.EntryTypeCount
import com.myenglishjourney.app.data.local.db.relation.EntryWithDetails
import com.myenglishjourney.app.data.local.db.relation.ReviewStatusCount
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.RelationKind
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {

    // ---- Observation ----

    @Transaction
    @Query("SELECT * FROM entries ORDER BY updatedAt DESC LIMIT :limit")
    fun observeRecentEntries(limit: Int): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT * FROM entries WHERE categoryId = :categoryId ORDER BY updatedAt DESC")
    fun observeEntriesInCategory(categoryId: Long): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT entries.* FROM entries INNER JOIN entry_tags ON entry_tags.entryId = entries.id WHERE entry_tags.tagId = :tagId ORDER BY entries.updatedAt DESC")
    fun observeEntriesWithTag(tagId: Long): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT entries.* FROM entries INNER JOIN session_entries ON session_entries.entryId = entries.id WHERE session_entries.sessionId = :sessionId ORDER BY entries.updatedAt DESC")
    fun observeEntriesForSession(sessionId: Long): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT * FROM entries WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun observeFavoriteEntries(): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT * FROM entries WHERE entryType = :type ORDER BY updatedAt DESC LIMIT :limit")
    fun observeEntriesByType(type: EntryType, limit: Int): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT * FROM entries WHERE lastViewedAt IS NOT NULL ORDER BY lastViewedAt DESC LIMIT :limit")
    fun observeRecentlyViewed(limit: Int): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT entries.* FROM entries INNER JOIN bookmarks ON bookmarks.entryId = entries.id ORDER BY bookmarks.createdAt DESC")
    fun observeBookmarkedEntries(): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT * FROM entries WHERE title LIKE '%' || :query || '%' ESCAPE '\\' OR notes LIKE '%' || :query || '%' ESCAPE '\\' ORDER BY updatedAt DESC LIMIT 200")
    fun searchEntries(query: String): Flow<List<EntryOverview>>

    @Transaction
    @Query("SELECT * FROM entries WHERE id = :id")
    fun observeEntryWithDetails(id: Long): Flow<EntryWithDetails?>

    @Query("SELECT COUNT(*) FROM entries")
    fun observeEntryCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM bookmarks")
    fun observeBookmarkCount(): Flow<Int>

    @Query("SELECT entryType, COUNT(*) as count FROM entries GROUP BY entryType")
    fun observeTypeCounts(): Flow<List<EntryTypeCount>>

    @Query("SELECT createdAt FROM entries WHERE createdAt >= :since")
    fun observeEntryTimestampsSince(since: Long): Flow<List<Long>>

    @Transaction
    @Query("SELECT * FROM entry_relations WHERE fromEntryId = :entryId OR toEntryId = :entryId")
    fun observeRelations(entryId: Long): Flow<List<EntryRelationEntity>>

    @Query("SELECT status, COUNT(*) as count FROM review_status GROUP BY status")
    fun observeReviewStatusCounts(): Flow<List<ReviewStatusCount>>

    // ---- Writes ----

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEntry(entry: EntryEntity): Long

    @Update
    suspend fun updateEntry(entry: EntryEntity)

    @Query("UPDATE entries SET title = :title, entryType = :type, categoryId = :categoryId, notes = :notes, sourceUrl = :sourceUrl, isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateEntryCore(
        id: Long,
        title: String,
        type: EntryType,
        categoryId: Long?,
        notes: String?,
        sourceUrl: String?,
        isFavorite: Boolean,
        updatedAt: Long
    )

    @Query("UPDATE entries SET isFavorite = :favorite, updatedAt = :updatedAt WHERE id = :entryId")
    suspend fun setFavorite(entryId: Long, favorite: Boolean, updatedAt: Long)

    @Query("UPDATE entries SET lastViewedAt = :viewedAt WHERE id = :entryId")
    suspend fun markViewed(entryId: Long, viewedAt: Long)

    @Query("DELETE FROM entries WHERE id = :entryId")
    suspend fun deleteEntry(entryId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabulary(vocabulary: EntryVocabularyEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEntryTag(crossRef: EntryTagCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE entryId = :entryId")
    suspend fun deleteBookmark(entryId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewStatus(status: ReviewStatusEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRelation(relation: EntryRelationEntity): Long

    @Query("DELETE FROM entry_relations WHERE id = :relationId")
    suspend fun deleteRelation(relationId: Long)

    // ---- Transactional composites ----

    @Transaction
    suspend fun insertEntryWithRelations(
        entry: EntryEntity,
        tagIds: List<Long>,
        vocabulary: EntryVocabularyEntity?
    ): Long {
        val entryId = insertEntry(entry)
        tagIds.forEach { tagId -> insertEntryTag(EntryTagCrossRef(entryId, tagId)) }
        vocabulary?.let { insertVocabulary(it.copy(entryId = entryId)) }
        return entryId
    }

    @Transaction
    suspend fun updateEntryFull(
        id: Long,
        title: String,
        type: EntryType,
        categoryId: Long?,
        notes: String?,
        sourceUrl: String?,
        isFavorite: Boolean,
        updatedAt: Long,
        vocabulary: EntryVocabularyEntity?
    ) {
        updateEntryCore(id, title, type, categoryId, notes, sourceUrl, isFavorite, updatedAt)
        if (vocabulary != null) insertVocabulary(vocabulary)
    }

    @Transaction
    suspend fun setBookmarked(entryId: Long, bookmarked: Boolean, now: Long) {
        if (bookmarked) {
            insertBookmark(BookmarkEntity(entryId = entryId, createdAt = now))
        } else {
            deleteBookmark(entryId)
        }
    }

    @Transaction
    suspend fun setReviewStatus(entryId: Long, kind: com.myenglishjourney.app.domain.model.ReviewStatus, now: Long) {
        insertReviewStatus(ReviewStatusEntity(entryId = entryId, status = kind, reviewCount = 0, lastReviewedAt = now))
    }
}
