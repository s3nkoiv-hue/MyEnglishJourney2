package com.myenglishjourney.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local cache for dictionary lookups, so previously fetched definitions stay
 * available offline. Online providers are integrated in a later phase.
 */
@Entity(
    tableName = "dictionary_cache",
    indices = [Index(value = ["word", "language"], unique = true)]
)
data class DictionaryCacheEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val word: String,
    val language: String = "en",
    val phonetic: String? = null,
    val partOfSpeech: String? = null,
    val definition: String? = null,
    val example: String? = null,
    val source: String,
    val cachedAt: Long
)
