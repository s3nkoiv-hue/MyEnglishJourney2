package com.myenglishjourney.app.domain.model

/** Kind of a recorded learning activity. */
enum class SessionKind { READING, VOCABULARY, GRAMMAR, LISTENING, WRITING, REVIEW, OTHER }

data class LearningSession(
    val id: Long,
    val title: String? = null,
    val kind: SessionKind,
    val startedAt: Long,
    val endedAt: Long? = null,
    val durationMinutes: Int? = null,
    val notes: String? = null
)
