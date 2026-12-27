package com.widgetpreneur.pdfprinter

import android.app.Activity
import com.google.android.play.core.review.ReviewManagerFactory

internal fun requestInAppReview(activity: Activity, model: WorkspaceModel) {
    if (!model.hasPremiumAccess || activity.isFinishing || activity.isDestroyed) {
        model.clearReviewPrompt()
        return
    }
    val manager = ReviewManagerFactory.create(activity)
    manager.requestReviewFlow().addOnCompleteListener { request ->
        if (!request.isSuccessful || activity.isFinishing || activity.isDestroyed) {
            model.clearReviewPrompt()
            return@addOnCompleteListener
        }
        Analytics.event("in_app_review_requested")
        manager.launchReviewFlow(activity, request.result).addOnCompleteListener {
            model.markReviewPrompted()
        }
    }
}
