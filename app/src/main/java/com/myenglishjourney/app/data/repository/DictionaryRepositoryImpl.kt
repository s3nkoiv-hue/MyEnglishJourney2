package com.myenglishjourney.app.data.repository

import com.myenglishjourney.app.core.util.AppResult
import com.myenglishjourney.app.core.util.runCatchingResult
import com.myenglishjourney.app.data.local.db.dao.DictionaryCacheDao
import com.myenglishjourney.app.data.local.db.entity.DictionaryCacheEntity
import com.myenglishjourney.app.data.mapper.toDomain
import com.myenglishjourney.app.domain.model.DictionaryLookup
import com.myenglishjourney.app.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Cache-first dictionary repository. The online provider (future phase) will be
 * plugged in behind the same interface: cache hit -> return, miss -> fetch,
 * store, return. Everything already cached works fully offline.
 */
class DictionaryRepositoryImpl(
    private val dictionaryCacheDao: DictionaryCacheDao
) : DictionaryRepository {

    override fun observeCachedLookup(word: String): Flow<DictionaryLookup?> =
        dictionaryCacheDao.observeLookup(word.trim()).map { it?.toDomain() }

    override suspend fun lookup(word: String): AppResult<DictionaryLookup> {
        val query = word.trim()
        if (query.isEmpty()) {
            return AppResult.Failure(message = "Empty lookup query")
        }
        val cached = dictionaryCacheDao.getLookup(query)
        return if (cached != null) {
            AppResult.Success(cached.toDomain())
        } else {
            // Online dictionary services are integrated in a later phase.
            AppResult.Failure(message = "No cached definition for \"$query\".")
        }
    }

    override suspend fun saveLookup(lookup: DictionaryLookup): AppResult<Unit> = runCatchingResult {
        dictionaryCacheDao.upsert(
            DictionaryCacheEntity(
                word = lookup.word.trim(),
                phonetic = lookup.phonetic,
                partOfSpeech = lookup.partOfSpeech,
                definition = lookup.definition,
                example = lookup.example,
                source = lookup.source,
                cachedAt = System.currentTimeMillis()
            )
        )
        Unit
    }

    override suspend fun clearCache(): AppResult<Unit> = runCatchingResult {
        dictionaryCacheDao.clearAll()
    }
}
