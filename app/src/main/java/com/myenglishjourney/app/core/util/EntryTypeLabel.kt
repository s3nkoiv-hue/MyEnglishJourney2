package com.myenglishjourney.app.core.util

import androidx.annotation.StringRes
import com.myenglishjourney.app.R
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.ReviewStatus
import com.myenglishjourney.app.domain.model.SessionKind

@StringRes
fun EntryType.labelRes(): Int = when (this) {
    EntryType.VOCABULARY -> R.string.entry_type_vocabulary
    EntryType.GRAMMAR -> R.string.entry_type_grammar
    EntryType.NOTE -> R.string.entry_type_note
    EntryType.ARTICLE -> R.string.entry_type_article
    EntryType.FACT -> R.string.entry_type_fact
    EntryType.HISTORY -> R.string.entry_type_history
    EntryType.DISCOVERY -> R.string.entry_type_discovery
    EntryType.OTHER -> R.string.entry_type_other
}

@StringRes
fun SessionKind.labelRes(): Int = when (this) {
    SessionKind.READING -> R.string.session_kind_reading
    SessionKind.VOCABULARY -> R.string.session_kind_vocabulary
    SessionKind.GRAMMAR -> R.string.session_kind_grammar
    SessionKind.LISTENING -> R.string.session_kind_listening
    SessionKind.WRITING -> R.string.session_kind_writing
    SessionKind.REVIEW -> R.string.session_kind_review
    SessionKind.OTHER -> R.string.session_kind_other
}

@StringRes
fun ReviewStatus.labelRes(): Int = when (this) {
    ReviewStatus.NEW -> R.string.review_status_new
    ReviewStatus.LEARNING -> R.string.review_status_learning
    ReviewStatus.FAMILIAR -> R.string.review_status_familiar
    ReviewStatus.MASTERED -> R.string.review_status_mastered
}
