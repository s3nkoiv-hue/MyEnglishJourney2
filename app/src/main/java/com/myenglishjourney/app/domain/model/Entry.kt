package com.myenglishjourney.app.domain.model

/** The knowledge entry types supported by the app. */
enum class EntryType {
    VOCABULARY, GRAMMAR, NOTE, ARTICLE, FACT, HISTORY, DISCOVERY, OTHER
}

/** Specialized content for vocabulary entries (1:1 with an entry). */
data class VocabularyDetails(
    val word: String,
    val phonetic: String? = null,
    val partOfSpeech: String? = null,
    val definition: String? = null,
    val example: String? = null,
    val synonyms: List<String> = emptyList()
)

/** Domain model of a saved knowledge entry. */
data class Entry(
    val id: Long,
    val title: String,
    val type: EntryType,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val notes: String? = null,
    val sourceUrl: String? = null,
    val isFavorite: Boolean = false,
    val isBookmarked: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    /** Last time the user opened this entry; null = never opened. */
    val lastViewedAt: Long? = null,
    val tags: List<Tag> = emptyList(),
    val vocabulary: VocabularyDetails? = null,
    val reviewStatus: ReviewStatus? = null
)
