package com.myenglishjourney.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.myenglishjourney.app.domain.model.RelationKind

/** Cross-entry connection (related entries / cross-category links). */
@Entity(
    tableName = "entry_relations",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["fromEntryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["toEntryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("fromEntryId"),
        Index("toEntryId"),
        Index(value = ["fromEntryId", "toEntryId", "kind"], unique = true)
    ]
)
data class EntryRelationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fromEntryId: Long,
    val toEntryId: Long,
    val kind: RelationKind,
    val note: String? = null,
    val createdAt: Long
)
