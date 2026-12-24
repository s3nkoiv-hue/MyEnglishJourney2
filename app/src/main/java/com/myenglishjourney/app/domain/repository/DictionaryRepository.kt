package com.myenglishjourney.app.domain.repository

import com.myenglishjourney.app.core.util.AppResult
import com.myenglishjourney.app.domain.model.DictionaryLookup
import kotlinx.coroutines.flow.Flow

/**
 * Cache-first dictionary access. The local cache is always available offline;
 * an online provider will be plugged in behind the same interface in a later phase.
 */
interface DictionaryRepository {
    fun observeCachedLookup(word: String): Flow<DictionaryLookup?>

    /** Returns a cached result if present; remote resolution arrives in a later phase. */
    suspend fun lookup(word: String): AppResult<DictionaryLookup>

    /** Stores a lookup in the local cache (used by the future online provider). */
    suspend fun saveLookup(lookup: DictionaryLookup): AppResult<Unit>

    suspend fun clearCache(): AppResult<Unit>
}
