package com.aura.ai.advanced.model

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.security.MessageDigest
import android.os.StatFs

/** Copies a user-selected GGUF into app-private storage; it never downloads models itself. */
class GgufModelRepository(context: Context) {
    private val appContext = context.applicationContext
    private val directory = File(appContext.filesDir, "aura/models").apply { mkdirs() }

    fun import(uri: Uri, id: String, displayName: String, contextLength: Int = 1024): GgufModel {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,48}")))
        require(contextLength in 256..8192) { "Contexto demasiado alto para el perfil móvil inicial" }
        val target = File(directory, "$id.gguf")
        val temporary = File(directory, "$id.importing")
        try {
            val stat = StatFs(directory.absolutePath)
            val freeBytes = stat.availableBytes
            require(freeBytes > MIN_FREE_SPACE_BYTES) {
                "No hay espacio libre suficiente para importar un modelo con seguridad."
            }
            val input = appContext.contentResolver.openInputStream(uri)
                ?: error("No se pudo abrir el archivo seleccionado")
            var copied = 0L
            BufferedInputStream(input).use { source ->
                BufferedOutputStream(temporary.outputStream()).use { sink ->
                    val buffer = ByteArray(1024 * 1024)
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        copied += count
                        require(copied <= MAX_MODEL_BYTES) { "El modelo supera el límite de importación de 3 GiB." }
                        require(copied + MIN_FREE_SPACE_BYTES < freeBytes) {
                            "La importación se detuvo para conservar espacio libre en el teléfono."
                        }
                        sink.write(buffer, 0, count)
                    }
                    sink.flush()
                }
            }
            require(copied >= 4L) { "El archivo está vacío o incompleto." }
            val model = GgufModel(id, displayName, temporary, sha256(temporary), contextLength)
            when (val result = GgufModelValidator.validate(model)) {
                ModelValidation.Valid -> Unit
                is ModelValidation.Invalid -> error(result.reason)
            }
            if (!temporary.renameTo(target)) error("No se pudo guardar el modelo en almacenamiento privado")
            return GgufModel(id, displayName, target, sha256(target), contextLength)
        } finally {
            temporary.delete()
        }
    }

    fun list(): List<GgufModel> = directory.listFiles { file -> file.isFile && file.extension == "gguf" }
        .orEmpty().sortedBy { it.name }.map { file ->
            GgufModel(file.nameWithoutExtension, file.nameWithoutExtension, file, sha256(file))
        }

    fun delete(id: String): Boolean {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,48}")))
        return File(directory, "$id.gguf").delete()
    }

    private companion object {
        const val MAX_MODEL_BYTES = 3L * 1024L * 1024L * 1024L
        const val MIN_FREE_SPACE_BYTES = 512L * 1024L * 1024L
    }

    private fun sha256(file: File): String = file.inputStream().use { input ->
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        while (true) { val count = input.read(buffer); if (count < 0) break; digest.update(buffer, 0, count) }
        digest.digest().joinToString("") { "%02x".format(it) }
    }
}
