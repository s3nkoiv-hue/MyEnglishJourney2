package com.myenglishjourney.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.myenglishjourney.app.data.local.db.entity.LearningSessionEntity
import com.myenglishjourney.app.data.local.db.entity.SessionEntryCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningSessionDao {

    @Query("SELECT * FROM learning_sessions ORDER BY startedAt DESC LIMIT :limit")
    fun observeRecentSessions(limit: Int): Flow<List<LearningSessionEntity>>

    @Query("SELECT * FROM learning_sessions WHERE id = :sessionId")
    fun observeSession(sessionId: Long): Flow<LearningSessionEntity?>

    @Query("SELECT COUNT(*) FROM learning_sessions")
    fun observeSessionCount(): Flow<Int>

    @Query("SELECT startedAt FROM learning_sessions WHERE startedAt >= :since")
    fun observeSessionTimestampsSince(since: Long): Flow<List<Long>>

    @Insert
    suspend fun insertSession(session: LearningSessionEntity): Long

    @Update
    suspend fun updateSession(session: LearningSessionEntity)

    @Query("DELETE FROM learning_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    suspend fun insertSessionEntry(crossRef: SessionEntryCrossRef)

    @Query("SELECT entryId FROM session_entries WHERE sessionId = :sessionId")
    suspend fun getEntryIdsForSession(sessionId: Long): List<Long>

    @Transaction
    suspend fun createSessionWithEntries(
        session: LearningSessionEntity,
        entryIds: List<Long>
    ): Long {
        val sessionId = insertSession(session)
        entryIds.forEach { entryId -> insertSessionEntry(SessionEntryCrossRef(sessionId, entryId)) }
        return sessionId
    }
}
