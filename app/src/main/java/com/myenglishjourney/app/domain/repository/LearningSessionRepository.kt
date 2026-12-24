package com.myenglishjourney.app.domain.repository

import com.myenglishjourney.app.core.util.AppResult
import com.myenglishjourney.app.domain.model.LearningSession
import com.myenglishjourney.app.domain.model.SessionKind
import kotlinx.coroutines.flow.Flow

interface LearningSessionRepository {
    fun observeRecentSessions(limit: Int = 20): Flow<List<LearningSession>>
    fun observeSession(id: Long): Flow<LearningSession?>
    fun observeSessionCount(): Flow<Int>
    fun observeSessionTimestampsSince(since: Long): Flow<List<Long>>

    suspend fun createSession(
        title: String?,
        kind: SessionKind,
        startedAt: Long,
        endedAt: Long?,
        durationMinutes: Int?,
        notes: String?,
        entryIds: List<Long>
    ): AppResult<Long>

    suspend fun deleteSession(sessionId: Long): AppResult<Unit>
}
