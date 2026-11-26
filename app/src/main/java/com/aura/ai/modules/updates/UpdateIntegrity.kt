package com.aura.ai.modules.updates
import java.io.File
import java.security.MessageDigest
/** Verifies a file against a trusted SHA-256. It never executes downloaded code. */
object UpdateIntegrity {
    fun sha256(file: File): String { val digest = MessageDigest.getInstance("SHA-256"); file.inputStream().use { input -> val buffer = ByteArray(8192); while (true) { val n = input.read(buffer); if (n < 0) break; digest.update(buffer, 0, n) } }; return digest.digest().joinToString("") { "%02x".format(it) } }
    fun verify(file: File, expectedHex: String): Boolean = file.isFile && expectedHex.matches(Regex("(?i)[0-9a-f]{64}")) && sha256(file).equals(expectedHex, true)
}
