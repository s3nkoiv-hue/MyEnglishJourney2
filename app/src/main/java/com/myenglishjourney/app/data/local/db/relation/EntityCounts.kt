package com.myenglishjourney.app.data.local.db.relation

/** Aggregate projection: row count per entity id (tags or collections). */
data class EntityCount(
    val id: Long,
    val count: Int
)
