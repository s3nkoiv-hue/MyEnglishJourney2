package com.myenglishjourney.app

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.myenglishjourney.app.data.local.db.MEJDatabase
import com.myenglishjourney.app.data.preferences.UserPreferencesStore
import com.myenglishjourney.app.data.preferences.mejDataStore
import com.myenglishjourney.app.data.repository.DictionaryRepositoryImpl
import com.myenglishjourney.app.data.repository.EntryRepositoryImpl
import com.myenglishjourney.app.data.repository.LearningSessionRepositoryImpl
import com.myenglishjourney.app.data.repository.TaxonomyRepositoryImpl
import com.myenglishjourney.app.domain.repository.DictionaryRepository
import com.myenglishjourney.app.domain.repository.EntryRepository
import com.myenglishjourney.app.domain.repository.LearningSessionRepository
import com.myenglishjourney.app.domain.repository.TaxonomyRepository

/**
 * Manual dependency container. Deliberately chosen over a DI framework:
 * the object graph is tiny and this keeps the dependency overhead at zero.
 * If the graph grows significantly, migrating to Hilt is still possible later.
 */
class MEJAppContainer(context: Context) {
    val database: MEJDatabase = MEJDatabase.create(context)

    val userPreferencesStore: UserPreferencesStore = UserPreferencesStore(context.mejDataStore)

    val entryRepository: EntryRepository = EntryRepositoryImpl(database.entryDao())
    val taxonomyRepository: TaxonomyRepository = TaxonomyRepositoryImpl(database.taxonomyDao())
    val learningSessionRepository: LearningSessionRepository =
        LearningSessionRepositoryImpl(database.learningSessionDao())
    val dictionaryRepository: DictionaryRepository =
        DictionaryRepositoryImpl(database.dictionaryCacheDao())
}

/** Access to the app container from composables. Provided in MainActivity. */
val LocalAppContainer = staticCompositionLocalOf<MEJAppContainer> {
    error("MEJAppContainer is not provided")
}
