package com.myenglishjourney.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntryCrossRef
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.TagEntity
import com.myenglishjourney.app.data.local.db.relation.EntityCount
import kotlinx.coroutines.flow.Flow

/** Categories, tags and collections (the library taxonomy). */
@Dao
interface TaxonomyDao {

    // ---- Categories ----

    @Query("SELECT * FROM categories ORDER BY sortOrder, name")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    fun observeCategoryCount(): Flow<Int>

    @Query("SELECT categoryId as id, COUNT(*) as count FROM entries WHERE categoryId IS NOT NULL GROUP BY categoryId")
    fun observeCategoryCounts(): Flow<List<EntityCount>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteCategory(categoryId: Long)

    // ---- Tags ----

    @Query("SELECT * FROM tags ORDER BY name")
    fun observeTags(): Flow<List<TagEntity>>

    @Query("SELECT COUNT(*) FROM tags")
    fun observeTagCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long

    @Query("DELETE FROM tags WHERE id = :tagId")
    suspend fun deleteTag(tagId: Long)

    @Query("SELECT et.tagId as id, COUNT(*) as count FROM entry_tags et GROUP BY et.tagId")
    fun observeTagCounts(): Flow<List<EntityCount>>

    // ---- Collections ----

    @Query("SELECT * FROM collections ORDER BY sortOrder, name")
    fun observeCollections(): Flow<List<CollectionEntity>>

    @Query("SELECT COUNT(*) FROM collections")
    fun observeCollectionCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollection(collectionId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCollectionEntry(crossRef: CollectionEntryCrossRef)

    @Query("DELETE FROM collection_entries WHERE collectionId = :collectionId AND entryId = :entryId")
    suspend fun deleteCollectionEntry(collectionId: Long, entryId: Long)

    @Query("SELECT ce.collectionId as id, COUNT(*) as count FROM collection_entries ce GROUP BY ce.collectionId")
    fun observeCollectionCounts(): Flow<List<EntityCount>>

    @Transaction
    @Query("SELECT entries.* FROM entries INNER JOIN collection_entries ON collection_entries.entryId = entries.id WHERE collection_entries.collectionId = :collectionId ORDER BY entries.updatedAt DESC")
    fun observeEntriesInCollection(collectionId: Long): Flow<List<EntryEntity>>
}
