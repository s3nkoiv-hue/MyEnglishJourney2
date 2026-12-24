package com.myenglishjourney.app.domain.model

/**
 * Result of a dictionary lookup. Delivered by a future online provider and
 * cached locally so lookups stay available offline.
 */
data class DictionaryLookup(
    val word: String,
    val phonetic: String? = null,
    val partOfSpeech: String? = null,
    val definition: String? = null,
    val example: String? = null,
    val source: String
)
