package com.aura.ai.advanced.evolution

import java.io.File
import java.security.MessageDigest

/** Integrity check only. A matching hash does not establish publisher trust; use signed releases. */
object UpdatePackageVerifier {
    fun sha256(file: File): String = file.inputStream().use { input ->
        val md = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(32 * 1024)
        while (true) { val n = input.read(buf); if (n < 0) break; md.update(buf, 0, n) }
        md.digest().joinToString("") { "%02x".format(it) }
    }
    fun matches(file: File, expectedHex: String): Boolean =
        expectedHex.matches(Regex("[a-fA-F0-9]{64}")) && sha256(file).equals(expectedHex, true)
}
