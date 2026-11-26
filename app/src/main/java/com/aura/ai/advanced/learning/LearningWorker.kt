package com.aura.ai.advanced.learning

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aura.ai.advanced.memory.EncryptedKnowledgeStore
import java.io.File
import java.security.MessageDigest

/** Imports only an explicitly authorized UTF-8 text file located inside app-private filesDir. */
class LearningWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val sourceId = inputData.getString("source_id") ?: return Result.failure()
        val authorized = inputData.getBoolean("user_authorized", false)
        val expectedHash = inputData.getString("sha256") ?: return Result.failure()
        val path = inputData.getString("private_file_path") ?: return Result.failure()
        if (!LearningWorkPolicy.mayProcess(LearningJob(sourceId, authorized, expectedHash))) return Result.failure()
        return try {
            val root = applicationContext.filesDir.canonicalFile
            val source = File(path).canonicalFile
            if (!source.path.startsWith(root.path + File.separator) || !source.isFile || source.length() > MAX_BYTES) return Result.failure()
            val bytes = source.readBytes()
            val actual = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
            if (!actual.equals(expectedHash, true)) return Result.failure()
            val content = bytes.toString(Charsets.UTF_8).trim()
            if (content.isBlank() || content.contains('\u0000')) return Result.failure()
            EncryptedKnowledgeStore(applicationContext).put(sourceId, content)
            Result.success()
        } catch (_: Exception) {
            Result.failure()
        }
    }
    companion object { const val MAX_BYTES = 2 * 1024 * 1024 }
}
