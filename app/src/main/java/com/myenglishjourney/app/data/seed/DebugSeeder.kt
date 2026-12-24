package com.myenglishjourney.app.data.seed

import androidx.room.withTransaction
import com.myenglishjourney.app.data.local.db.MEJDatabase
import com.myenglishjourney.app.data.local.db.entity.BookmarkEntity
import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryTagCrossRef
import com.myenglishjourney.app.data.local.db.entity.EntryVocabularyEntity
import com.myenglishjourney.app.data.local.db.entity.LearningSessionEntity
import com.myenglishjourney.app.data.local.db.entity.ReviewStatusEntity
import com.myenglishjourney.app.data.local.db.entity.SessionEntryCrossRef
import com.myenglishjourney.app.data.local.db.entity.TagEntity
import com.myenglishjourney.app.data.preferences.UserPreferencesStore
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.ReviewStatus
import com.myenglishjourney.app.domain.model.SessionKind
import kotlinx.coroutines.flow.first

/**
 * DEBUG-ONLY test data. Runs once (flagged in DataStore) and never in release
 * builds. Lets you verify database creation, CRUD, persistence across restarts
 * and offline behaviour with real rows. Delete the app data to re-seed.
 */
class DebugSeeder(
    private val database: MEJDatabase,
    private val userPreferencesStore: UserPreferencesStore
) {

    suspend fun seedOnceIfNeeded() {
        if (userPreferencesStore.isDebugSeedComplete()) return
        if (database.entryDao().observeEntryCount().first() > 0) {
            userPreferencesStore.markDebugSeedComplete()
            return
        }
        seed()
        userPreferencesStore.markDebugSeedComplete()
    }

    private suspend fun seed() {
        val now = System.currentTimeMillis()
        val entryDao = database.entryDao()
        val taxonomyDao = database.taxonomyDao()
        val sessionDao = database.learningSessionDao()

        database.withTransaction {
            val vocabularyCat = taxonomyDao.insertCategory(
                CategoryEntity(name = "Vocabulary", sortOrder = 0, createdAt = now, updatedAt = now)
            )
            val grammarCat = taxonomyDao.insertCategory(
                CategoryEntity(name = "Grammar", sortOrder = 1, createdAt = now, updatedAt = now)
            )
            taxonomyDao.insertCategory(
                CategoryEntity(name = "Curiosities", sortOrder = 2, createdAt = now, updatedAt = now)
            )

            val tagEtymology = taxonomyDao.insertTag(TagEntity(name = "etymology", createdAt = now))
            val tagAdvanced = taxonomyDao.insertTag(TagEntity(name = "advanced", createdAt = now))
            val tagWriting = taxonomyDao.insertTag(TagEntity(name = "writing", createdAt = now))

            val serendipityId = entryDao.insertEntry(
                EntryEntity(
                    title = "Serendipity",
                    entryType = EntryType.VOCABULARY,
                    categoryId = vocabularyCat,
                    createdAt = now,
                    updatedAt = now
                )
            )
            entryDao.insertVocabulary(
                EntryVocabularyEntity(
                    entryId = serendipityId,
                    word = "serendipity",
                    phonetic = "/\u02CCser\u0259n\u02C8d\u026Ap\u0259ti/",
                    partOfSpeech = "noun",
                    definition = "The occurrence of events by chance in a happy or beneficial way.",
                    example = "A fortunate stroke of serendipity brought the two friends together.",
                    synonyms = "lucky chance, fluke, happy accident"
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(serendipityId, tagEtymology))
            entryDao.insertEntryTag(EntryTagCrossRef(serendipityId, tagAdvanced))

            val zeroConditionalId = entryDao.insertEntry(
                EntryEntity(
                    title = "Zero conditional",
                    entryType = EntryType.GRAMMAR,
                    categoryId = grammarCat,
                    notes = "If + present simple, present simple. Used for general truths.",
                    createdAt = now,
                    updatedAt = now
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(zeroConditionalId, tagWriting))

            val shakespeareId = entryDao.insertEntry(
                EntryEntity(
                    title = "Words coined by Shakespeare",
                    entryType = EntryType.FACT,
                    notes = "Shakespeare is often credited with coining over 1,700 words, such as 'lonely' and 'assassination'.",
                    createdAt = now,
                    updatedAt = now
                )
            )

            entryDao.insertBookmark(BookmarkEntity(entryId = serendipityId, createdAt = now))
            entryDao.insertReviewStatus(
                ReviewStatusEntity(
                    entryId = serendipityId,
                    status = ReviewStatus.LEARNING,
                    reviewCount = 2,
                    lastReviewedAt = now
                )
            )

            val sessionId = sessionDao.insertSession(
                LearningSessionEntity(
                    title = "Reading practice",
                    kind = SessionKind.READING,
                    startedAt = now - 3_600_000,
                    endedAt = now - 2_100_000,
                    durationMinutes = 25,
                    notes = "Read two articles, saved three new words."
                )
            )
            sessionDao.insertSessionEntry(SessionEntryCrossRef(sessionId, serendipityId))
            sessionDao.insertSessionEntry(SessionEntryCrossRef(sessionId, shakespeareId))
        }
    }
}
