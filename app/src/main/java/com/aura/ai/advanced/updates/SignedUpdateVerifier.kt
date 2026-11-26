package com.aura.ai.advanced.updates

import java.io.File
import java.security.MessageDigest
import java.security.PublicKey
import java.security.Signature
import java.util.Base64

/** Verifies package bytes and publisher signature. The public key must be pinned by the app developer. */
object SignedUpdateVerifier {
    fun verify(file: File, expectedSha256: String, signatureBase64: String, trustedKey: PublicKey): Boolean {
        if (!file.isFile || !expectedSha256.matches(Regex("[a-fA-F0-9]{64}"))) return false
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) { val count = input.read(buffer); if (count < 0) break; digest.update(buffer, 0, count) }
        }
        val actual = digest.digest()
        if (!actual.joinToString("") { "%02x".format(it) }.equals(expectedSha256, true)) return false
        return runCatching {
            val verifier = Signature.getInstance("SHA256withECDSA")
            verifier.initVerify(trustedKey)
            verifier.update(actual)
            verifier.verify(Base64.getDecoder().decode(signatureBase64))
        }.getOrDefault(false)
    }
}
