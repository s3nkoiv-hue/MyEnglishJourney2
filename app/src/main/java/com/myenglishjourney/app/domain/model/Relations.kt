package com.myenglishjourney.app.domain.model

/** How two entries relate to each other. */
enum class RelationKind { RELATED, DERIVED_FROM, CONTRASTS_WITH, PREREQUISITE_OF }

data class EntryRelation(
    val id: Long,
    val fromEntryId: Long,
    val toEntryId: Long,
    val kind: RelationKind,
    val note: String? = null,
    val createdAt: Long = 0L
)
