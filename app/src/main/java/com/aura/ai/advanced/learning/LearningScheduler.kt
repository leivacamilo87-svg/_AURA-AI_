package com.aura.ai.advanced.learning

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

/** Schedules a local-only import. Network is explicitly not required. */
object LearningScheduler {
    fun enqueue(context: Context, sourceId: String, privateFilePath: String, sha256: String, userAuthorized: Boolean) {
        require(sourceId.isNotBlank() && privateFilePath.isNotBlank())
        val input = Data.Builder()
            .putString("source_id", sourceId)
            .putString("private_file_path", privateFilePath)
            .putString("sha256", sha256)
            .putBoolean("user_authorized", userAuthorized)
            .build()
        val request = OneTimeWorkRequestBuilder<LearningWorker>()
            .setInputData(input)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build())
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork("aura-learn-$sourceId", ExistingWorkPolicy.KEEP, request)
    }
}
