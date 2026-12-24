package com.myenglishjourney.app.data.seed

import androidx.room.withTransaction
import com.myenglishjourney.app.data.local.db.MEJDatabase
import com.myenglishjourney.app.data.local.db.entity.BookmarkEntity
import com.myenglishjourney.app.data.local.db.entity.CategoryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryEntity
import com.myenglishjourney.app.data.local.db.entity.EntryRelationEntity
import com.myenglishjourney.app.data.local.db.entity.EntryTagCrossRef
import com.myenglishjourney.app.data.local.db.entity.EntryVocabularyEntity
import com.myenglishjourney.app.data.local.db.entity.LearningSessionEntity
import com.myenglishjourney.app.data.local.db.entity.ReviewStatusEntity
import com.myenglishjourney.app.data.local.db.entity.SessionEntryCrossRef
import com.myenglishjourney.app.data.local.db.entity.TagEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntity
import com.myenglishjourney.app.data.local.db.entity.CollectionEntryCrossRef
import com.myenglishjourney.app.data.preferences.UserPreferencesStore
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.RelationKind
import com.myenglishjourney.app.domain.model.ReviewStatus
import com.myenglishjourney.app.domain.model.SessionKind
import kotlinx.coroutines.flow.first

private const val DAY_MS = 24L * 60L * 60L * 1000L
private const val HOUR_MS = 60L * 60L * 1000L

/**
 * DEBUG-ONLY demonstration data. Runs once (flagged in DataStore), never in
 * release builds. Phase 2 grows this into a realistic library so every
 * screen, chart and detail view has truthful local content to render.
 * Delete the app data (or uninstall) to re-seed.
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

    private fun at(now: Long, daysAgo: Int, hoursAgo: Int = 0): Long =
        now - daysAgo * DAY_MS - hoursAgo * HOUR_MS

    private suspend fun seed() {
        val now = System.currentTimeMillis()
        val entryDao = database.entryDao()
        val taxonomyDao = database.taxonomyDao()
        val sessionDao = database.learningSessionDao()

        database.withTransaction {
            // ---- Categories ----
            val vocabularyCat = taxonomyDao.insertCategory(
                CategoryEntity(
                    name = "Vocabulary",
                    description = "Words, phrases and idioms you meet",
                    colorArgb = 0xFF35D9C6.toInt(),
                    sortOrder = 0,
                    createdAt = now,
                    updatedAt = now
                )
            )
            val grammarCat = taxonomyDao.insertCategory(
                CategoryEntity(
                    name = "Grammar",
                    description = "Rules, structures and patterns",
                    colorArgb = 0xFF9F7BFF.toInt(),
                    sortOrder = 1,
                    createdAt = now,
                    updatedAt = now
                )
            )
            val readingCat = taxonomyDao.insertCategory(
                CategoryEntity(
                    name = "Reading",
                    description = "Articles and things worth reading",
                    colorArgb = 0xFF5B9DFF.toInt(),
                    sortOrder = 2,
                    createdAt = now,
                    updatedAt = now
                )
            )
            val cultureCat = taxonomyDao.insertCategory(
                CategoryEntity(
                    name = "Culture and history",
                    description = "Origins and stories behind English",
                    colorArgb = 0xFFFF6E96.toInt(),
                    sortOrder = 3,
                    createdAt = now,
                    updatedAt = now
                )
            )
            val notesCat = taxonomyDao.insertCategory(
                CategoryEntity(
                    name = "Notes",
                    description = "Quick thoughts and reminders",
                    colorArgb = 0xFFFFB454.toInt(),
                    sortOrder = 4,
                    createdAt = now,
                    updatedAt = now
                )
            )
            val curiositiesCat = taxonomyDao.insertCategory(
                CategoryEntity(
                    name = "Curiosities",
                    description = "Facts and discoveries",
                    colorArgb = 0xFF58D68D.toInt(),
                    sortOrder = 5,
                    createdAt = now,
                    updatedAt = now
                )
            )

            // ---- Tags ----
            val tagEtymology = taxonomyDao.insertTag(TagEntity(name = "etymology", createdAt = now))
            val tagAdvanced = taxonomyDao.insertTag(TagEntity(name = "advanced", createdAt = now))
            val tagIelts = taxonomyDao.insertTag(TagEntity(name = "ielts", createdAt = now))
            val tagWriting = taxonomyDao.insertTag(TagEntity(name = "writing", createdAt = now))
            val tagPronunciation = taxonomyDao.insertTag(TagEntity(name = "pronunciation", createdAt = now))
            val tagPhrasal = taxonomyDao.insertTag(TagEntity(name = "phrasal-verbs", createdAt = now))
            val tagTravel = taxonomyDao.insertTag(TagEntity(name = "travel", createdAt = now))
            val tagReading = taxonomyDao.insertTag(TagEntity(name = "reading", createdAt = now))
            val tagListening = taxonomyDao.insertTag(TagEntity(name = "listening", createdAt = now))
            val tagExam = taxonomyDao.insertTag(TagEntity(name = "exam-prep", createdAt = now))

            // ---- Entries ----
            val serendipityId = entryDao.insertEntry(
                EntryEntity(
                    title = "Serendipity",
                    entryType = EntryType.VOCABULARY,
                    categoryId = vocabularyCat,
                    isFavorite = true,
                    createdAt = at(now, 21),
                    updatedAt = at(now, 21)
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

            val petrichorId = entryDao.insertEntry(
                EntryEntity(
                    title = "Petrichor",
                    entryType = EntryType.VOCABULARY,
                    categoryId = vocabularyCat,
                    isFavorite = true,
                    createdAt = at(now, 18),
                    updatedAt = at(now, 18)
                )
            )
            entryDao.insertVocabulary(
                EntryVocabularyEntity(
                    entryId = petrichorId,
                    word = "petrichor",
                    phonetic = "/\u02C8petr\u026Ak\u0254\u02D0r/",
                    partOfSpeech = "noun",
                    definition = "The pleasant, earthy smell that follows rain falling on dry ground.",
                    example = "The petrichor rose from the pavement as the storm passed.",
                    synonyms = "scent of rain"
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(petrichorId, tagEtymology))
            entryDao.insertEntryTag(EntryTagCrossRef(petrichorId, tagAdvanced))

            val quixoticId = entryDao.insertEntry(
                EntryEntity(
                    title = "Quixotic",
                    entryType = EntryType.VOCABULARY,
                    categoryId = vocabularyCat,
                    createdAt = at(now, 15),
                    updatedAt = at(now, 15)
                )
            )
            entryDao.insertVocabulary(
                EntryVocabularyEntity(
                    entryId = quixoticId,
                    word = "quixotic",
                    phonetic = "/kw\u026Ak\u02C8s\u0252t\u026Ak/",
                    partOfSpeech = "adjective",
                    definition = "Exceedingly idealistic; unrealistic and impractical.",
                    example = "A quixotic plan to cycle across the continent in a week.",
                    synonyms = "idealistic, impractical, romantic"
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(quixoticId, tagEtymology))
            entryDao.insertEntryTag(EntryTagCrossRef(quixoticId, tagAdvanced))

            val ephemeralId = entryDao.insertEntry(
                EntryEntity(
                    title = "Ephemeral",
                    entryType = EntryType.VOCABULARY,
                    categoryId = vocabularyCat,
                    isFavorite = true,
                    createdAt = at(now, 12),
                    updatedAt = at(now, 12)
                )
            )
            entryDao.insertVocabulary(
                EntryVocabularyEntity(
                    entryId = ephemeralId,
                    word = "ephemeral",
                    phonetic = "/\u026A\u02C8fem(\u0259)r\u0259l/",
                    partOfSpeech = "adjective",
                    definition = "Lasting for a very short time.",
                    example = "Fame on the internet is ephemeral.",
                    synonyms = "fleeting, transient, momentary"
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(ephemeralId, tagIelts))
            entryDao.insertEntryTag(EntryTagCrossRef(ephemeralId, tagAdvanced))

            val thunderId = entryDao.insertEntry(
                EntryEntity(
                    title = "Steal someone's thunder",
                    entryType = EntryType.VOCABULARY,
                    categoryId = vocabularyCat,
                    createdAt = at(now, 8),
                    updatedAt = at(now, 8)
                )
            )
            entryDao.insertVocabulary(
                EntryVocabularyEntity(
                    entryId = thunderId,
                    word = "steal someone's thunder",
                    partOfSpeech = "idiom",
                    definition = "To take attention or praise away from someone by doing something better or by doing it first.",
                    example = "He stole my thunder by announcing the news before I could."
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(thunderId, tagAdvanced))
            entryDao.insertEntryTag(EntryTagCrossRef(thunderId, tagIelts))

            val wanderlustId = entryDao.insertEntry(
                EntryEntity(
                    title = "Wanderlust",
                    entryType = EntryType.VOCABULARY,
                    categoryId = vocabularyCat,
                    createdAt = at(now, 5),
                    updatedAt = at(now, 5)
                )
            )
            entryDao.insertVocabulary(
                EntryVocabularyEntity(
                    entryId = wanderlustId,
                    word = "wanderlust",
                    phonetic = "/\u02C8w\u00E6nd\u0259rl\u028Cst/",
                    partOfSpeech = "noun",
                    definition = "A strong desire to travel and explore the world.",
                    example = "Wanderlust pushed her to book a one-way ticket.",
                    synonyms = "itchy feet, travel bug"
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(wanderlustId, tagTravel))
            entryDao.insertEntryTag(EntryTagCrossRef(wanderlustId, tagEtymology))

            val butterflyId = entryDao.insertEntry(
                EntryEntity(
                    title = "Butterfly effect",
                    entryType = EntryType.VOCABULARY,
                    categoryId = vocabularyCat,
                    createdAt = at(now, 2),
                    updatedAt = at(now, 2)
                )
            )
            entryDao.insertVocabulary(
                EntryVocabularyEntity(
                    entryId = butterflyId,
                    word = "butterfly effect",
                    phonetic = "/\u02C8b\u028Ct\u0259fla\u026A \u026A\u02C8fekt/",
                    partOfSpeech = "phrase",
                    definition = "A small change that leads to large, unpredictable consequences.",
                    example = "A missed train became the butterfly effect that changed his whole career.",
                    synonyms = "ripple effect"
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(butterflyId, tagAdvanced))
            entryDao.insertEntryTag(EntryTagCrossRef(butterflyId, tagEtymology))

            val zeroConditionalId = entryDao.insertEntry(
                EntryEntity(
                    title = "Zero conditional",
                    entryType = EntryType.GRAMMAR,
                    categoryId = grammarCat,
                    notes = "If + present simple, present simple. Used for general truths.\nExample: If you heat ice, it melts.",
                    createdAt = at(now, 20),
                    updatedAt = at(now, 20)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(zeroConditionalId, tagWriting))

            val firstConditionalId = entryDao.insertEntry(
                EntryEntity(
                    title = "First conditional",
                    entryType = EntryType.GRAMMAR,
                    categoryId = grammarCat,
                    notes = "If + present simple, will + base verb. Real future possibilities.\nExample: If it rains tomorrow, we will stay home.",
                    createdAt = at(now, 16),
                    updatedAt = at(now, 16)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(firstConditionalId, tagWriting))
            entryDao.insertEntryTag(EntryTagCrossRef(firstConditionalId, tagIelts))

            val presentPerfectId = entryDao.insertEntry(
                EntryEntity(
                    title = "Present perfect vs past simple",
                    entryType = EntryType.GRAMMAR,
                    categoryId = grammarCat,
                    isFavorite = true,
                    notes = "Present perfect connects the past to now; past simple marks finished time.\nFinished-time markers: yesterday, in 2019, last week.\nExample: I have lived here for years vs I lived there in 2019.",
                    createdAt = at(now, 10),
                    updatedAt = at(now, 10)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(presentPerfectId, tagIelts))
            entryDao.insertEntryTag(EntryTagCrossRef(presentPerfectId, tagExam))

            val usedToId = entryDao.insertEntry(
                EntryEntity(
                    title = "Used to vs would",
                    entryType = EntryType.GRAMMAR,
                    categoryId = grammarCat,
                    notes = "Both describe past habits. Would needs a time reference and sounds more narrative.\nExample: We used to walk to school. Every summer we would walk to the lake.",
                    createdAt = at(now, 6),
                    updatedAt = at(now, 6)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(usedToId, tagWriting))

            val makeDoId = entryDao.insertEntry(
                EntryEntity(
                    title = "Make vs do collocations",
                    entryType = EntryType.GRAMMAR,
                    categoryId = grammarCat,
                    notes = "Make: decisions, mistakes, progress. Do: homework, favors, business.\nExample: She made a mistake; he did the dishes.",
                    createdAt = at(now, 5),
                    updatedAt = at(now, 5)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(makeDoId, tagIelts))
            entryDao.insertEntryTag(EntryTagCrossRef(makeDoId, tagExam))

            val spacedRepetitionId = entryDao.insertEntry(
                EntryEntity(
                    title = "The science of spaced repetition",
                    entryType = EntryType.ARTICLE,
                    categoryId = readingCat,
                    sourceUrl = "https://www.gwern.net/Spaced-repetition",
                    notes = "Research summaries on spaced repetition. Revisit intervals beat cramming; the curve of forgetting is real but gentle if you review early.",
                    createdAt = at(now, 13),
                    updatedAt = at(now, 13)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(spacedRepetitionId, tagReading))
            entryDao.insertEntryTag(EntryTagCrossRef(spacedRepetitionId, tagExam))

            val spellingId = entryDao.insertEntry(
                EntryEntity(
                    title = "Why English spelling is so strange",
                    entryType = EntryType.ARTICLE,
                    categoryId = readingCat,
                    sourceUrl = "https://www.bbc.co.uk/learningenglish",
                    notes = "Explains the Great Vowel Shift and why knight keeps a silent k. Pronunciation moved; spelling stayed put.",
                    createdAt = at(now, 9),
                    updatedAt = at(now, 9)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(spellingId, tagReading))
            entryDao.insertEntryTag(EntryTagCrossRef(spellingId, tagEtymology))

            val shakespeareId = entryDao.insertEntry(
                EntryEntity(
                    title = "Words coined by Shakespeare",
                    entryType = EntryType.FACT,
                    categoryId = cultureCat,
                    notes = "Shakespeare is often credited with the first recorded use of over 1,700 words, among them lonely, assassination and eyeball.",
                    createdAt = at(now, 17),
                    updatedAt = at(now, 17)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(shakespeareId, tagEtymology))
            entryDao.insertEntryTag(EntryTagCrossRef(shakespeareId, tagReading))

            val frenchId = entryDao.insertEntry(
                EntryEntity(
                    title = "One third of English comes from French",
                    entryType = EntryType.FACT,
                    categoryId = cultureCat,
                    notes = "After 1066, Norman French flooded English. Beef, mutton and pork share their roots with boeuf, mouton and porc.",
                    createdAt = at(now, 11),
                    updatedAt = at(now, 11)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(frenchId, tagEtymology))

            val okId = entryDao.insertEntry(
                EntryEntity(
                    title = "The story of OK",
                    entryType = EntryType.HISTORY,
                    categoryId = cultureCat,
                    isFavorite = true,
                    notes = "Most likely born in an 1830s Boston newspaper fad for humorous abbreviations: oll korrect. Popularized by Martin Van Buren's campaign, then carried around the world by the telegraph.",
                    createdAt = at(now, 14),
                    updatedAt = at(now, 14)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(okId, tagEtymology))
            entryDao.insertEntryTag(EntryTagCrossRef(okId, tagAdvanced))

            val sandwichId = entryDao.insertEntry(
                EntryEntity(
                    title = "Sandwich, the hungry earl",
                    entryType = EntryType.HISTORY,
                    categoryId = cultureCat,
                    notes = "Named after John Montagu, the 4th Earl of Sandwich, who refused to leave the gaming table and asked for meat between slices of bread.",
                    createdAt = at(now, 7),
                    updatedAt = at(now, 7)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(sandwichId, tagEtymology))

            val gobbledygookId = entryDao.insertEntry(
                EntryEntity(
                    title = "Found: gobbledygook",
                    entryType = EntryType.DISCOVERY,
                    categoryId = curiositiesCat,
                    notes = "Spotted in a news article. It means speech or writing that is nonsensical or overly complicated, coined in 1944 by a Texas congressman mocking bureaucratic language.",
                    createdAt = at(now, 4),
                    updatedAt = at(now, 4)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(gobbledygookId, tagReading))
            entryDao.insertEntryTag(EntryTagCrossRef(gobbledygookId, tagAdvanced))

            val clueId = entryDao.insertEntry(
                EntryEntity(
                    title = "Found: clue was originally clew",
                    entryType = EntryType.DISCOVERY,
                    categoryId = curiositiesCat,
                    notes = "A clew was the ball of thread Theseus used to escape the labyrinth. The spelling drifted but the idea of a guiding thread stayed.",
                    createdAt = at(now, 2),
                    updatedAt = at(now, 2)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(clueId, tagEtymology))

            val revisitId = entryDao.insertEntry(
                EntryEntity(
                    title = "Words to revisit this week",
                    entryType = EntryType.NOTE,
                    categoryId = notesCat,
                    notes = "Quixotic, petrichor, steal someone's thunder. Use each one in a sentence today.",
                    createdAt = at(now, 3),
                    updatedAt = at(now, 3)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(revisitId, tagExam))

            val podcastId = entryDao.insertEntry(
                EntryEntity(
                    title = "Podcast ideas for listening practice",
                    entryType = EntryType.NOTE,
                    categoryId = notesCat,
                    notes = "Six Minute English for commutes. One episode per ride, then write down three new phrases.",
                    createdAt = at(now, 1),
                    updatedAt = at(now, 1)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(podcastId, tagListening))

            val listeningLogId = entryDao.insertEntry(
                EntryEntity(
                    title = "Listening log: first week",
                    entryType = EntryType.OTHER,
                    categoryId = notesCat,
                    notes = "Five sessions of Six Minute English. Understanding news intros is getting easier.",
                    createdAt = at(now, 2),
                    updatedAt = at(now, 2)
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(listeningLogId, tagListening))

            val spacedPlanId = entryDao.insertEntry(
                EntryEntity(
                    title = "How I plan to use spaced repetition",
                    entryType = EntryType.NOTE,
                    categoryId = notesCat,
                    notes = "Review new words after one day, three days, then a week. Keep every session under fifteen minutes.",
                    createdAt = now,
                    updatedAt = now
                )
            )
            entryDao.insertEntryTag(EntryTagCrossRef(spacedPlanId, tagExam))
            entryDao.insertEntryTag(EntryTagCrossRef(spacedPlanId, tagReading))

            // ---- Bookmarks, favorites meta and review statuses ----
            entryDao.insertBookmark(BookmarkEntity(entryId = spacedRepetitionId, createdAt = at(now, 12)))
            entryDao.insertBookmark(BookmarkEntity(entryId = spellingId, createdAt = at(now, 8)))
            entryDao.insertBookmark(BookmarkEntity(entryId = shakespeareId, createdAt = at(now, 16)))

            entryDao.insertReviewStatus(ReviewStatusEntity(serendipityId, ReviewStatus.LEARNING, 3, at(now, 0, 3)))
            entryDao.insertReviewStatus(ReviewStatusEntity(petrichorId, ReviewStatus.FAMILIAR, 5, at(now, 1)))
            entryDao.insertReviewStatus(ReviewStatusEntity(quixoticId, ReviewStatus.LEARNING, 2, at(now, 0, 3)))
            entryDao.insertReviewStatus(ReviewStatusEntity(ephemeralId, ReviewStatus.NEW, 0, null))
            entryDao.insertReviewStatus(ReviewStatusEntity(wanderlustId, ReviewStatus.FAMILIAR, 4, at(now, 2)))
            entryDao.insertReviewStatus(ReviewStatusEntity(butterflyId, ReviewStatus.NEW, 0, null))
            entryDao.insertReviewStatus(ReviewStatusEntity(zeroConditionalId, ReviewStatus.MASTERED, 6, at(now, 4)))
            entryDao.insertReviewStatus(ReviewStatusEntity(firstConditionalId, ReviewStatus.FAMILIAR, 3, at(now, 5)))
            entryDao.insertReviewStatus(ReviewStatusEntity(presentPerfectId, ReviewStatus.LEARNING, 2, at(now, 1)))
            entryDao.insertReviewStatus(ReviewStatusEntity(okId, ReviewStatus.FAMILIAR, 2, at(now, 3)))
            entryDao.insertReviewStatus(ReviewStatusEntity(makeDoId, ReviewStatus.LEARNING, 1, at(now, 2)))

            // ---- Relations ----
            entryDao.insertRelation(EntryRelationEntity(fromEntryId = serendipityId, toEntryId = petrichorId, kind = RelationKind.RELATED, createdAt = at(now, 18)))
            entryDao.insertRelation(EntryRelationEntity(fromEntryId = zeroConditionalId, toEntryId = firstConditionalId, kind = RelationKind.PREREQUISITE_OF, createdAt = at(now, 16)))
            entryDao.insertRelation(EntryRelationEntity(fromEntryId = shakespeareId, toEntryId = okId, kind = RelationKind.RELATED, createdAt = at(now, 14)))
            entryDao.insertRelation(EntryRelationEntity(fromEntryId = butterflyId, toEntryId = serendipityId, kind = RelationKind.RELATED, createdAt = at(now, 2)))

            // ---- Collections ----
            val ieltsCollectionId = taxonomyDao.insertCollection(
                CollectionEntity(name = "IELTS essentials", description = "High-yield words and rules for exam day", sortOrder = 0, createdAt = now, updatedAt = now)
            )
            val storiesCollectionId = taxonomyDao.insertCollection(
                CollectionEntity(name = "Words with stories", description = "Entries whose origin is as good as their meaning", sortOrder = 1, createdAt = now, updatedAt = now)
            )
            val grammarCollectionId = taxonomyDao.insertCollection(
                CollectionEntity(name = "Grammar that matters", description = "The rules that change how you sound", sortOrder = 2, createdAt = now, updatedAt = now)
            )
            val dailyCollectionId = taxonomyDao.insertCollection(
                CollectionEntity(name = "Daily practice", description = "A shortlist to revisit often", sortOrder = 3, createdAt = now, updatedAt = now)
            )
            listOf(ephemeralId, presentPerfectId, makeDoId, thunderId).forEach { entryId ->
                taxonomyDao.insertCollectionEntry(CollectionEntryCrossRef(ieltsCollectionId, entryId, now))
            }
            listOf(serendipityId, petrichorId, quixoticId, okId, sandwichId, butterflyId).forEach { entryId ->
                taxonomyDao.insertCollectionEntry(CollectionEntryCrossRef(storiesCollectionId, entryId, now))
            }
            listOf(zeroConditionalId, firstConditionalId, usedToId, presentPerfectId).forEach { entryId ->
                taxonomyDao.insertCollectionEntry(CollectionEntryCrossRef(grammarCollectionId, entryId, now))
            }
            listOf(wanderlustId, clueId, okId, spacedRepetitionId).forEach { entryId ->
                taxonomyDao.insertCollectionEntry(CollectionEntryCrossRef(dailyCollectionId, entryId, now))
            }

            // ---- Learning sessions (last 14 days) ----
            fun session(
                daysAgo: Int,
                hoursAgo: Int,
                title: String?,
                kind: SessionKind,
                minutes: Int,
                notes: String?,
                linked: List<Long> = emptyList()
            ): Long {
                val startedAt = at(now, daysAgo, hoursAgo)
                val id = sessionDao.insertSession(
                    LearningSessionEntity(
                        title = title,
                        kind = kind,
                        startedAt = startedAt,
                        endedAt = startedAt + minutes * 60L * 1000L,
                        durationMinutes = minutes,
                        notes = notes
                    )
                )
                linked.forEach { entryId -> sessionDao.insertSessionEntry(SessionEntryCrossRef(id, entryId)) }
                return id
            }

            session(0, 5, "Reviewed five words", SessionKind.REVIEW, 15, "Quixotic and petrichor are finally sticking.", listOf(serendipityId, quixoticId))
            session(0, 8, "New words from a podcast", SessionKind.VOCABULARY, 20, "Two gems from one episode.", listOf(butterflyId, thunderId))
            session(1, 10, "Six Minute English commute", SessionKind.LISTENING, 30, "Episode about city planning.", listOf(podcastId))
            session(2, 11, "BBC article on spelling", SessionKind.READING, 25, "The Great Vowel Shift is a great story.", listOf(spellingId, clueId))
            session(3, 9, "Conditionals drill", SessionKind.GRAMMAR, 20, "Zero and first, ten sentences each.", listOf(zeroConditionalId, firstConditionalId))
            session(4, 15, "Etymology rabbit hole", SessionKind.VOCABULARY, 15, "OK and sandwich in one sitting.", listOf(okId, sandwichId))
            session(5, 10, "IELTS task 2 practice", SessionKind.WRITING, 40, "Timed essay on transport.", listOf(makeDoId, presentPerfectId))
            session(6, 12, "Quick flashcard round", SessionKind.REVIEW, 10, null)
            session(7, 9, "Podcast while cooking", SessionKind.LISTENING, 20, "Half attention, still useful.")
            session(9, 11, "Long-read weekend", SessionKind.READING, 35, "Slow, careful reading. Three new collocations.", listOf(shakespeareId))
            session(11, 10, "Used to vs would exercises", SessionKind.GRAMMAR, 30, "Would still slips in news contexts.", listOf(usedToId))
            session(13, 10, "Planned the study week", SessionKind.OTHER, 15, "Fifteen minutes a day feels sustainable.")
        }
    }
}
