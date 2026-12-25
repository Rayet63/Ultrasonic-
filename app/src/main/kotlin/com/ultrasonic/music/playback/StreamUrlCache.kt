/**
 * Ultrasonic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.ultrasonic.music.playback

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import timber.log.Timber
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * Persistent TTL cache for resolved stream URLs, keyed by media id and quality
 * namespace (e.g. `abc123#HI_RES_LOSSLESS`). YouTube/CDN URLs stay valid for a
 * few hours; keeping them across app launches lets the first track of a new
 * session start immediately instead of waiting for a network resolve.
 *
 * Bounded (MAX_ENTRIES) and pruned on every write. Writes happen on a single
 * background thread so disk IO never blocks playback.
 */
class StreamUrlCache(context: Context) {
    private data class Entry(val url: String, val expiresAt: Long)

    private val file = File(context.filesDir, FILE_NAME)
    private val entries = ConcurrentHashMap<String, Entry>()
    private val writer = Executors.newSingleThreadExecutor { r ->
        Thread(r, "StreamUrlCacheWriter").apply { isDaemon = true }
    }

    init {
        runCatching { load() }
            .onFailure { Timber.tag(TAG).w(it, "Failed to load persistent stream URL cache") }
    }

    fun get(key: String, now: Long = System.currentTimeMillis()): String? {
        val entry = entries[key] ?: return null
        if (entry.expiresAt <= now + MIN_VALIDITY_MARGIN_MS) {
            entries.remove(key, entry)
            return null
        }
        return entry.url
    }

    fun put(key: String, url: String, expiresInSeconds: Int, now: Long = System.currentTimeMillis()) {
        if (url.isBlank()) return
        val ttlSeconds = expiresInSeconds.takeIf { it > 0 } ?: DEFAULT_TTL_SECONDS
        val expiresAt = now + ttlSeconds * 1000L - MIN_VALIDITY_MARGIN_MS
        if (expiresAt <= now) return
        entries[key] = Entry(url, expiresAt)
        persistAsync()
    }

    fun remove(key: String) {
        if (entries.remove(key) != null) persistAsync()
    }

    fun clear() {
        entries.clear()
        persistAsync()
    }

    private fun load() {
        if (!file.exists()) return
        val text = file.readText()
        if (text.isBlank()) return
        val array = JSONArray(text)
        val now = System.currentTimeMillis()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val key = obj.optString("key")
            val url = obj.optString("url")
            val expiresAt = obj.optLong("expiresAt")
            if (key.isNotBlank() && url.isNotBlank() && expiresAt > now + MIN_VALIDITY_MARGIN_MS) {
                entries[key] = Entry(url, expiresAt)
            }
        }
    }

    private fun persistAsync() {
        val snapshot = entries.entries
            .sortedByDescending { it.value.expiresAt }
            .take(MAX_ENTRIES)
            .map { it.key to it.value }
        writer.execute {
            runCatching {
                val array = JSONArray()
                snapshot.forEach { (key, entry) ->
                    array.put(
                        JSONObject()
                            .put("key", key)
                            .put("url", entry.url)
                            .put("expiresAt", entry.expiresAt)
                    )
                }
                val temp = File(file.parentFile, "$FILE_NAME.tmp")
                temp.writeText(array.toString())
                if (!temp.renameTo(file)) {
                    file.writeText(array.toString())
                    temp.delete()
                }
            }.onFailure { Timber.tag(TAG).w(it, "Failed to save persistent stream URL cache") }
        }
    }

    companion object {
        private const val TAG = "StreamUrlCache"
        private const val FILE_NAME = "stream_url_cache.json"
        private const val MAX_ENTRIES = 300
        private const val DEFAULT_TTL_SECONDS = 3600
        private const val MIN_VALIDITY_MARGIN_MS = 60_000L
    }
}
