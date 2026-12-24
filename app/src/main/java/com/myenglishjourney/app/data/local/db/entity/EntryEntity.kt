package com.myenglishjourney.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.myenglishjourney.app.domain.model.EntryType

@Entity(
    tableName = "entries",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            // Deleting a category keeps its entries (they become uncategorized).
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("categoryId"),
        Index("entryType"),
        Index("createdAt"),
        Index("updatedAt")
    ]
)
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val entryType: EntryType,
    val categoryId: Long? = null,
    val notes: String? = null,
    val sourceUrl: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val lastViewedAt: Long? = null
)
