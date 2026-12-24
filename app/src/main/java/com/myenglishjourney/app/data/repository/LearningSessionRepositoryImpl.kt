package com.myenglishjourney.app.data.repository

import com.myenglishjourney.app.core.util.AppResult
import com.myenglishjourney.app.core.util.runCatchingResult
import com.myenglishjourney.app.data.local.db.dao.LearningSessionDao
import com.myenglishjourney.app.data.local.db.entity.LearningSessionEntity
import com.myenglishjourney.app.data.mapper.toDomain
import com.myenglishjourney.app.domain.model.LearningSession
import com.myenglishjourney.app.domain.model.SessionKind
import com.myenglishjourney.app.domain.repository.LearningSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LearningSessionRepositoryImpl(
    private val learningSessionDao: LearningSessionDao
) : LearningSessionRepository {

    override fun observeRecentSessions(limit: Int): Flow<List<LearningSession>> =
        learningSessionDao.observeRecentSessions(limit).map { list -> list.map { it.toDomain() } }

    override fun observeSession(id: Long): Flow<LearningSession?> =
        learningSessionDao.observeSession(id).map { it?.toDomain() }

    override fun observeSessionCount(): Flow<Int> = learningSessionDao.observeSessionCount()

    override fun observeSessionTimestampsSince(since: Long): Flow<List<Long>> =
        learningSessionDao.observeSessionTimestampsSince(since)

    override suspend fun createSession(
        title: String?,
        kind: SessionKind,
        startedAt: Long,
        endedAt: Long?,
        durationMinutes: Int?,
        notes: String?,
        entryIds: List<Long>
    ): AppResult<Long> = runCatchingResult {
        learningSessionDao.createSessionWithEntries(
            session = LearningSessionEntity(
                title = title?.trim(),
                kind = kind,
                startedAt = startedAt,
                endedAt = endedAt,
                durationMinutes = durationMinutes,
                notes = notes
            ),
            entryIds = entryIds
        )
    }

    override suspend fun deleteSession(sessionId: Long): AppResult<Unit> = runCatchingResult {
        learningSessionDao.deleteSession(sessionId)
    }
}
