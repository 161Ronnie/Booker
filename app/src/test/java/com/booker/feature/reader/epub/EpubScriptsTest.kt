package com.booker.feature.reader.epub

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EpubScriptsTest {

    @Test
    fun jsStringLiteral_escapesQuotesBackslashesAndNewlines() {
        assertEquals("\"a\\\"b\\\\c\\nd\"", jsStringLiteral("a\"b\\c\nd"))
    }

    @Test
    fun jsStringLiteral_neverContainsARawClosingTag() {
        assertFalse(jsStringLiteral("</style><script>").contains("</"))
    }

    @Test
    fun css_usesTheGivenColoursSizeAndSpacing() {
        val css = buildReaderCss("#FAF8F3", "#1D1B16", "#5E5A50", 20, 1.5f)

        assertTrue(css.contains("background: #FAF8F3 !important"))
        assertTrue(css.contains("color: #1D1B16 !important"))
        assertTrue(css.contains("font-size: 20px !important"))
        assertTrue(css.contains("line-height: 1.50 !important"))
    }

    @Test
    fun applyStyleScript_restoresAnExplicitOffset_orKeepsThePosition() {
        assertTrue(buildApplyStyleScript("body{}", 0.25f).contains("var target = 0.25000;"))
        assertTrue(buildApplyStyleScript("body{}", null).contains("var target = null;"))
    }

    @Test
    fun mimeTypes_chaptersAreServedAsHtml() {
        assertEquals("text/html", mimeTypeFor("chapter1.xhtml"))
        assertEquals("text/css", mimeTypeFor("style.CSS"))
        assertEquals("image/jpeg", mimeTypeFor("cover.jpeg"))
        assertEquals("font/woff2", mimeTypeFor("f.woff2"))
        assertEquals("application/octet-stream", mimeTypeFor("data.bin"))
    }
}
