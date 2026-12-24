package com.myenglishjourney.app.domain.model

data class Category(
    val id: Long,
    val name: String,
    val description: String? = null,
    val colorArgb: Int? = null,
    val iconKey: String? = null,
    val sortOrder: Int = 0
)

data class Tag(
    val id: Long,
    val name: String
)

/** Named after "KnowledgeCollection" to avoid confusion with kotlin.collections.Collection. */
data class KnowledgeCollection(
    val id: Long,
    val name: String,
    val description: String? = null,
    val sortOrder: Int = 0
)
