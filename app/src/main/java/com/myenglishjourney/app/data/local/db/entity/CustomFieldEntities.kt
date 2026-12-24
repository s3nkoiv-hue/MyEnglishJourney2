package com.myenglishjourney.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.FieldKind

/** Custom field definition for an entry type (null entryType = shared across all types). */
@Entity(
    tableName = "field_definitions",
    indices = [Index(value = ["entryType", "name"], unique = true)]
)
data class FieldDefinitionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val entryType: EntryType? = null,
    val name: String,
    val kind: FieldKind,
    /** Comma-separated options for SELECT fields. */
    val options: String? = null,
    val isRequired: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long
)

/** Value of a custom field on a concrete entry; unique per (entry, definition). */
@Entity(
    tableName = "field_values",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FieldDefinitionEntity::class,
            parentColumns = ["id"],
            childColumns = ["definitionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("entryId"),
        Index("definitionId"),
        Index(value = ["entryId", "definitionId"], unique = true)
    ]
)
data class FieldValueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val entryId: Long,
    val definitionId: Long,
    val valueText: String
)
