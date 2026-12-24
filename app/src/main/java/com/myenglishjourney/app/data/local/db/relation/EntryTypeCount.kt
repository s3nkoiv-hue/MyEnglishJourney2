package com.myenglishjourney.app.data.local.db.relation

import com.myenglishjourney.app.domain.model.EntryType

/** Aggregate projection: how many entries exist per entry type. */
data class EntryTypeCount(
    val entryType: EntryType,
    val count: Int
)
