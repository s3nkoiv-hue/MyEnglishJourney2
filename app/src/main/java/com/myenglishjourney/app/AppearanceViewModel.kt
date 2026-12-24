package com.myenglishjourney.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myenglishjourney.app.data.preferences.UserPreferencesStore
import com.myenglishjourney.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Exposes persisted appearance preferences to the app theme. */
class AppearanceViewModel(
    userPreferencesStore: UserPreferencesStore
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = userPreferencesStore.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences.DEFAULT)
}
