package com.myenglishjourney.app.domain.repository

import com.myenglishjourney.app.core.util.AppResult
import com.myenglishjourney.app.domain.model.Category
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.KnowledgeCollection
import com.myenglishjourney.app.domain.model.Tag
import kotlinx.coroutines.flow.Flow

interface TaxonomyRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observeCategoryCount(): Flow<Int>
    fun observeCategoryCounts(): Flow<Map<Long, Int>>
    fun observeTags(): Flow<List<Tag>>
    fun observeTagCount(): Flow<Int>
    fun observeTagCounts(): Flow<Map<Long, Int>>
    fun observeCollections(): Flow<List<KnowledgeCollection>>
    fun observeCollectionCount(): Flow<Int>
    fun observeCollectionCounts(): Flow<Map<Long, Int>>
    fun observeEntriesInCollection(collectionId: Long): Flow<List<Entry>>

    suspend fun createCategory(name: String, description: String?): AppResult<Long>
    suspend fun deleteCategory(categoryId: Long): AppResult<Unit>
    suspend fun createTag(name: String): AppResult<Long>
    suspend fun deleteTag(tagId: Long): AppResult<Unit>
    suspend fun createCollection(name: String, description: String?): AppResult<Long>
    suspend fun deleteCollection(collectionId: Long): AppResult<Unit>
    suspend fun addEntryToCollection(collectionId: Long, entryId: Long): AppResult<Unit>
    suspend fun removeEntryFromCollection(collectionId: Long, entryId: Long): AppResult<Unit>
}
