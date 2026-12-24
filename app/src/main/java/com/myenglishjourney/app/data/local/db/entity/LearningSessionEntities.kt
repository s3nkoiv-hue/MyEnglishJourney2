package com.myenglishjourney.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.myenglishjourney.app.domain.model.SessionKind

/** A manually recorded learning session. */
@Entity(
    tableName = "learning_sessions",
    indices = [Index("startedAt")]
)
data class LearningSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String? = null,
    val kind: SessionKind,
    val startedAt: Long,
    val endedAt: Long? = null,
    val durationMinutes: Int? = null,
    val notes: String? = null
)

/** Links entries studied during a session. */
@Entity(
    tableName = "session_entries",
    primaryKeys = ["sessionId", "entryId"],
    foreignKeys = [
        ForeignKey(
            entity = LearningSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("entryId")]
)
data class SessionEntryCrossRef(
    val sessionId: Long,
    val entryId: Long
)
