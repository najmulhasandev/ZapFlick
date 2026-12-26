package com.najmulcodes.zapflick.data.ytdlp

/**
 * Keeps the last few yt-dlp info JSONs in memory, so one video is looked up once, not three times.
 * Entries expire quickly because the media links inside them are temporary.
 */
class InfoCache(
    private val ttlMillis: Long = 10 * 60 * 1000L,
    private val maxEntries: Int = 4,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private class Entry(val json: String, val storedAt: Long)

    private val entries = LinkedHashMap<String, Entry>()

    @Synchronized
    fun get(key: String): String? {
        val entry = entries[key] ?: return null
        if (now() - entry.storedAt < ttlMillis) return entry.json
        entries.remove(key)
        return null
    }

    @Synchronized
    fun put(key: String, json: String) {
        entries.remove(key)
        entries[key] = Entry(json, now())
        while (entries.size > maxEntries) entries.remove(entries.keys.first())
    }

    @Synchronized
    fun remove(key: String) {
        entries.remove(key)
    }

    @Synchronized
    fun clear() = entries.clear()
}
