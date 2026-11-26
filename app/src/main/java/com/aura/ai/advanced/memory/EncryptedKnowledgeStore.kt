package com.aura.ai.advanced.memory

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** AES-256-GCM encrypted, app-private note store backed by an Android Keystore key. */
class EncryptedKnowledgeStore(context: Context) {
    private val directory = File(context.filesDir, "aura/knowledge").apply { mkdirs() }
    private val keyAlias = "aura.knowledge.aes.v1"
    private val transformation = "AES/GCM/NoPadding"

    fun put(id: String, text: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,80}"))) { "Identificador no válido" }
        require(text.isNotBlank()) { "El contenido está vacío" }
        require(text.toByteArray(Charsets.UTF_8).size <= 2 * 1024 * 1024) { "La memoria supera 2 MiB" }
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        cipher.updateAAD(id.toByteArray(Charsets.UTF_8))
        val encrypted = cipher.doFinal(text.toByteArray(Charsets.UTF_8))
        val target = File(directory, "$id.aes")
        val temp = File(directory, "$id.tmp")
        temp.outputStream().use { out ->
            out.write(byteArrayOf(1)) // format version
            out.write(cipher.iv.size)
            out.write(cipher.iv)
            out.write(encrypted)
            out.fd.sync()
        }
        try { Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE) }
        catch (error: Exception) { temp.delete(); throw error }
    }

    fun get(id: String): String? {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,80}")))
        val file = File(directory, "$id.aes")
        if (!file.isFile) return null
        val bytes = file.readBytes()
        require(bytes.size > 14 && bytes[0].toInt() == 1) { "Registro cifrado inválido" }
        val ivLength = bytes[1].toInt() and 0xff
        require(ivLength in 12..16 && bytes.size > 2 + ivLength)
        val iv = bytes.copyOfRange(2, 2 + ivLength)
        val payload = bytes.copyOfRange(2 + ivLength, bytes.size)
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        cipher.updateAAD(id.toByteArray(Charsets.UTF_8))
        return cipher.doFinal(payload).toString(Charsets.UTF_8)
    }

    fun delete(id: String): Boolean {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,80}")))
        return File(directory, "$id.aes").delete()
    }

    private fun getOrCreateKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(keyAlias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build())
        return generator.generateKey()
    }
}
