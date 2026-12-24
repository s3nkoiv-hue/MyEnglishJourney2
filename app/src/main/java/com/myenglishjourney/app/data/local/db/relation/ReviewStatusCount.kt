package com.myenglishjourney.app.data.local.db.relation

import com.myenglishjourney.app.domain.model.ReviewStatus

/** Aggregate projection: how many entries hold each review status. */
data class ReviewStatusCount(
    val status: ReviewStatus,
    val count: Int
)
