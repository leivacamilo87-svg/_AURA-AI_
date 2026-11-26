package com.aura.ai.advanced.updates

import java.io.File
import java.util.zip.ZipInputStream

/** Safe extraction helper for data/assets only. It deliberately refuses executable APK/DEX/JAR payloads. */
object SafeArchivePolicy {
    fun extractDataArchive(zipFile: File, destination: File, maxEntries: Int = 500, maxTotalBytes: Long = 50L * 1024 * 1024) {
        require(zipFile.isFile)
        val root = destination.canonicalFile
        require(root.exists() || root.mkdirs())
        require(root.list()?.isEmpty() == true) { "El directorio de destino debe estar vacío (usa una carpeta de staging nueva)" }
        var entries = 0
        var total = 0L
        ZipInputStream(zipFile.inputStream().buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries++
                require(entries <= maxEntries) { "Demasiados archivos en el paquete" }
                val name = entry.name.replace('\\', '/')
                require(!name.startsWith('/') && name.removeSuffix("/").split('/').none { it == ".." || it.isEmpty() || it == "." }) { "Ruta ZIP no permitida" }
                val lower = name.lowercase()
                require(!lower.endsWith(".apk") && !lower.endsWith(".dex") && !lower.endsWith(".jar") && !lower.endsWith(".so")) { "No se permiten ejecutables en actualizaciones de datos" }
                val output = File(root, name).canonicalFile
                require(output.path.startsWith(root.path + File.separator)) { "Ruta fuera del destino" }
                if (entry.isDirectory) output.mkdirs() else {
                    output.parentFile?.mkdirs()
                    output.outputStream().use { out ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val count = zip.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= maxTotalBytes) { "El paquete supera el límite de tamaño" }
                            out.write(buffer, 0, count)
                        }
                    }
                }
                zip.closeEntry()
            }
        }
    }
}
