package com.aura.ai.modules.memory

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject
import com.aura.ai.modules.security.SecretStore

/**
 * Local memory encrypted at rest with AES-GCM/Android Keystore.
 * A one-time migration imports entries from the previous plaintext SQLite store,
 * then removes the legacy database after the encrypted copy has been persisted.
 */
class MemoryRepository(context: Context) {
    private val app = context.applicationContext
    private val secrets = SecretStore(app)
    private val lock = Any()
    private var entries: MutableList<MemoryEntry> = loadOrMigrate()

    fun remember(text: String, tag: String = "general"): Long = synchronized(lock) {
        val clean = text.trim().take(3_000)
        require(clean.isNotEmpty()) { "La memoria no puede estar vacía." }
        val id = (entries.maxOfOrNull { it.id } ?: 0L) + 1L
        entries.add(MemoryEntry(id, clean, tag.trim().ifBlank { "general" }.take(80), System.currentTimeMillis()))
        while (entries.size > MAX_ENTRIES) entries.removeAt(0)
        persist()
        id
    }

    fun search(query: String, limit: Int = 30): List<MemoryEntry> = synchronized(lock) {
        val safeLimit = limit.coerceIn(1, 100)
        val q = query.trim()
        val result = if (q.isEmpty()) entries else entries.filter {
            it.body.contains(q, ignoreCase = true) || it.tag.contains(q, ignoreCase = true)
        }
        result.sortedByDescending { it.createdAt }.take(safeLimit)
    }

    fun recent(limit: Int = 30): List<MemoryEntry> = search("", limit)

    fun delete(id: Long): Boolean = synchronized(lock) {
        val removed = entries.removeAll { it.id == id }
        if (removed) persist()
        removed
    }

    fun clear() = synchronized(lock) {
        entries.clear()
        persist()
    }

    /** No open database handle is retained; kept for the existing Activity lifecycle API. */
    fun close() = Unit

    private fun loadOrMigrate(): MutableList<MemoryEntry> {
        if (secrets.contains(STORAGE_KEY)) {
            val encrypted = secrets.get(STORAGE_KEY)
                ?: error("La memoria cifrada existe, pero no se pudo descifrar. Se conservarán los datos para recuperación.")
            return decode(encrypted)
        }

        // Do not create an empty encrypted store and delete the old database when
        // legacy reading fails. Preserving the source is safer than silent data loss.
        val legacyFileExists = app.getDatabasePath(LEGACY_DB).isFile
        val migrated = if (legacyFileExists) readLegacyDatabase() else mutableListOf()
        secrets.put(STORAGE_KEY, encode(migrated))
        if (legacyFileExists) {
            check(app.deleteDatabase(LEGACY_DB)) {
                "La memoria se cifró, pero no se pudo retirar la base antigua. Se conservará para recuperación."
            }
        }
        return migrated
    }

    private fun readLegacyDatabase(): MutableList<MemoryEntry> {
        val helper = LegacyMemoryDb(app)
        return try {
            helper.readableDatabase.rawQuery(
                "SELECT id, body, tag, created_at FROM memories ORDER BY created_at DESC", null
            ).use { cursor ->
                buildList {
                    while (cursor.moveToNext()) add(
                        MemoryEntry(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getLong(3))
                    )
                }.toMutableList()
            }
        } finally {
            helper.close()
        }
    }

    private fun persist() = secrets.put(STORAGE_KEY, encode(entries))

    private fun encode(values: List<MemoryEntry>): String {
        val array = JSONArray()
        values.takeLast(MAX_ENTRIES).forEach { item ->
            array.put(JSONObject().put("id", item.id).put("body", item.body)
                .put("tag", item.tag).put("createdAt", item.createdAt))
        }
        return array.toString()
    }

    private fun decode(raw: String): MutableList<MemoryEntry> {
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(MemoryEntry(item.getLong("id"), item.getString("body"),
                    item.optString("tag", "general"), item.getLong("createdAt")))
            }
        }.takeLast(MAX_ENTRIES).toMutableList()
    }

    private class LegacyMemoryDb(context: Context) : SQLiteOpenHelper(context, LEGACY_DB, null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE memories (id INTEGER PRIMARY KEY AUTOINCREMENT, body TEXT NOT NULL, tag TEXT NOT NULL, created_at INTEGER NOT NULL)")
        }
        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }

    private companion object {
        const val STORAGE_KEY = "encrypted_memory_entries_v1"
        const val LEGACY_DB = "aura_memory.db"
        const val MAX_ENTRIES = 300
    }
}

data class MemoryEntry(val id: Long, val body: String, val tag: String, val createdAt: Long)
