package com.esoislamerpothe.app.core.backup

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import java.io.IOException

object LocalBackup {
    private fun snapshot(context: Context): Map<String, Map<String, *>> =
        BackupCodec.groups().associateWith { context.getSharedPreferences(it, Context.MODE_PRIVATE).all }

    fun export(context: Context, uri: Uri) {
        val bytes = BackupCodec.encode(snapshot(context))
        val stream = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open output")
        stream.use { it.write(bytes) }
    }

    fun preview(context: Context, uri: Uri): Map<String, Map<String, Any>> {
        val stream = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open input")
        return stream.use { BackupCodec.decode(BackupCodec.readBounded(it)) }
    }

    private fun write(prefs: SharedPreferences, data: Map<String, *>): Boolean {
        val edit = prefs.edit().clear()
        for ((key, value) in data) when (value) {
            is String -> edit.putString(key, value)
            is Long -> edit.putLong(key, value)
            is Int -> edit.putInt(key, value)
            is Boolean -> edit.putBoolean(key, value)
            is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
            else -> throw IOException("Unsupported data type")
        }
        return edit.commit()
    }

    /** Decode fully before writing. If a write fails, try to restore the pre-import snapshot. */
    fun restore(context: Context, data: Map<String, Map<String, Any>>) {
        val old = snapshot(context)
        try {
            for ((group, fields) in data) {
                if (!write(context.getSharedPreferences(group, Context.MODE_PRIVATE), fields)) throw IOException("Write failed")
            }
        } catch (e: Exception) {
            val rolledBack = old.entries.map { (group, fields) ->
                runCatching { write(context.getSharedPreferences(group, Context.MODE_PRIVATE), fields) }.getOrDefault(false)
            }.all { it }
            if (!rolledBack) throw IOException("Restore and rollback failed", e)
            throw e
        }
    }
}
