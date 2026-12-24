package com.myenglishjourney.app.data.repository

import com.myenglishjourney.app.core.util.AppResult
import com.myenglishjourney.app.core.util.runCatchingResult
import com.myenglishjourney.app.data.local.db.dao.TaxonomyDao
import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntryCrossRef
import com.myenglishjourney.app.data.local.db.entity.TagEntity
import com.myenglishjourney.app.data.mapper.toDomain
import com.myenglishjourney.app.data.mapper.toDomainEntry
import com.myenglishjourney.app.domain.model.Category
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.KnowledgeCollection
import com.myenglishjourney.app.domain.model.Tag
import com.myenglishjourney.app.domain.repository.TaxonomyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaxonomyRepositoryImpl(
    private val taxonomyDao: TaxonomyDao
) : TaxonomyRepository {

    override fun observeCategories(): Flow<List<Category>> =
        taxonomyDao.observeCategories().map { list -> list.map { it.toDomain() } }

    override fun observeCategoryCount(): Flow<Int> = taxonomyDao.observeCategoryCount()

    override fun observeCategoryCounts(): Flow<Map<Long, Int>> =
        taxonomyDao.observeCategoryCounts().map { list -> list.associate { it.id to it.count } }

    override fun observeTags(): Flow<List<Tag>> =
        taxonomyDao.observeTags().map { list -> list.map { it.toDomain() } }

    override fun observeTagCount(): Flow<Int> = taxonomyDao.observeTagCount()

    override fun observeTagCounts(): Flow<Map<Long, Int>> =
        taxonomyDao.observeTagCounts().map { list -> list.associate { it.id to it.count } }

    override fun observeCollections(): Flow<List<KnowledgeCollection>> =
        taxonomyDao.observeCollections().map { list -> list.map { it.toDomain() } }

    override fun observeCollectionCount(): Flow<Int> = taxonomyDao.observeCollectionCount()

    override fun observeCollectionCounts(): Flow<Map<Long, Int>> =
        taxonomyDao.observeCollectionCounts().map { list -> list.associate { it.id to it.count } }

    override fun observeEntriesInCollection(collectionId: Long): Flow<List<Entry>> =
        taxonomyDao.observeEntriesInCollection(collectionId)
            .map { list -> list.map { it.toDomainEntry() } }

    override suspend fun createCategory(name: String, description: String?): AppResult<Long> = runCatchingResult {
        val now = System.currentTimeMillis()
        taxonomyDao.insertCategory(
            CategoryEntity(name = name.trim(), description = description?.trim(), createdAt = now, updatedAt = now)
        )
    }

    override suspend fun deleteCategory(categoryId: Long): AppResult<Unit> = runCatchingResult {
        taxonomyDao.deleteCategory(categoryId)
    }

    override suspend fun createTag(name: String): AppResult<Long> = runCatchingResult {
        // IGNORE keeps duplicate tag names from failing; returns the existing row's id.
        taxonomyDao.insertTag(TagEntity(name = name.trim(), createdAt = System.currentTimeMillis()))
    }

    override suspend fun deleteTag(tagId: Long): AppResult<Unit> = runCatchingResult {
        taxonomyDao.deleteTag(tagId)
    }

    override suspend fun createCollection(name: String, description: String?): AppResult<Long> = runCatchingResult {
        val now = System.currentTimeMillis()
        taxonomyDao.insertCollection(
            CollectionEntity(
                name = name.trim(),
                description = description?.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    override suspend fun deleteCollection(collectionId: Long): AppResult<Unit> = runCatchingResult {
        taxonomyDao.deleteCollection(collectionId)
    }

    override suspend fun addEntryToCollection(collectionId: Long, entryId: Long): AppResult<Unit> = runCatchingResult {
        taxonomyDao.insertCollectionEntry(
            CollectionEntryCrossRef(collectionId = collectionId, entryId = entryId, addedAt = System.currentTimeMillis())
        )
        Unit
    }

    override suspend fun removeEntryFromCollection(collectionId: Long, entryId: Long): AppResult<Unit> = runCatchingResult {
        taxonomyDao.deleteCollectionEntry(collectionId, entryId)
    }
}
