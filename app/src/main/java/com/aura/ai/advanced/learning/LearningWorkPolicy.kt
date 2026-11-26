package com.aura.ai.advanced.learning

/** Policy boundary for scheduled learning. Only explicitly imported, user-authorized files are eligible. */
data class LearningJob(val sourceId: String, val userAuthorized: Boolean, val contentSha256: String)

object LearningWorkPolicy {
    fun mayProcess(job: LearningJob): Boolean = job.sourceId.isNotBlank() && job.userAuthorized &&
        job.contentSha256.matches(Regex("[a-fA-F0-9]{64}"))
}
