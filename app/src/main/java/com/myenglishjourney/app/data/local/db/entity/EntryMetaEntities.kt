package com.myenglishjourney.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.myenglishjourney.app.domain.model.ReviewStatus

/** A saved bookmark on an entry; 1:1 (entryId is the PK). */
@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class BookmarkEntity(
    @PrimaryKey val entryId: Long,
    val createdAt: Long,
    val note: String? = null
)

/** Manual review status of an entry; 1:1. */
@Entity(
    tableName = "review_status",
    foreignKeys = [
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ReviewStatusEntity(
    @PrimaryKey val entryId: Long,
    val status: ReviewStatus,
    val reviewCount: Int = 0,
    val lastReviewedAt: Long? = null
)
