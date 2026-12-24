package com.myenglishjourney.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/** Specialized content for vocabulary entries; 1:1 with an entry (entryId is the PK). */
@Entity(
    tableName = "entry_vocabulary",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class EntryVocabularyEntity(
    @PrimaryKey val entryId: Long,
    val word: String,
    val phonetic: String? = null,
    val partOfSpeech: String? = null,
    val definition: String? = null,
    val example: String? = null,
    /** Comma-separated; parsed in the mapper. Kept simple to avoid converters. */
    val synonyms: String? = null
)
