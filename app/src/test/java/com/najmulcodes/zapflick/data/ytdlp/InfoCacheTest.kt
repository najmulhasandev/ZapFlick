package com.najmulcodes.zapflick.data.ytdlp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InfoCacheTest {
    private var time = 0L
    private val cache = InfoCache(ttlMillis = 100, maxEntries = 2, now = { time })

    @Test
    fun entryExpires() {
        cache.put("a", "1")
        time = 99
        assertEquals("1", cache.get("a"))
        time = 100
        assertNull(cache.get("a"))
    }

    @Test
    fun oldestEntryIsDropped() {
        cache.put("a", "1")
        cache.put("b", "2")
        cache.put("c", "3")
        assertNull(cache.get("a"))
        assertEquals("3", cache.get("c"))
    }
}
