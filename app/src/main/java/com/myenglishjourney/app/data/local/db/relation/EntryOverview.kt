package com.myenglishjourney.app.data.local.db.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryEntity

/** Lightweight entry projection for lists: entry + its category. */
data class EntryOverview(
    @Embedded val entry: EntryEntity,
    @Relation(parentColumn = "categoryId", entityColumn = "id")
    val category: CategoryEntity?
)
