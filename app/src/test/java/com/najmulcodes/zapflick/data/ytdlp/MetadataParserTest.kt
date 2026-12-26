package com.najmulcodes.zapflick.data.ytdlp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MetadataParserTest {
    @Test
    fun readsFields() {
        val result = MetadataParser.parse("u", """{"title":"Clip","duration":12.7,"uploader":"Me"}""")
        assertEquals("Clip", result.title)
        assertEquals(12L, result.durationSeconds)
        assertEquals("Me", result.uploader)
    }

    @Test
    fun handlesMissingAndNullValues() {
        val result = MetadataParser.parse("u", """{"title":null,"thumbnail":""}""")
        assertEquals("u", result.title)
        assertNull(result.thumbnailUrl)
        assertNull(result.durationSeconds)
    }
}
