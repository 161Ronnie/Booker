package com.booker.data.local.epub

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EpubExtractorTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun zipOf(vararg entries: Pair<String, String>): ByteArrayInputStream {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            for ((name, content) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray())
                zip.closeEntry()
            }
        }
        return ByteArrayInputStream(bytes.toByteArray())
    }

    @Test
    fun extractsFilesAndFolders() {
        val target = File(temporaryFolder.root, "book")

        EpubExtractor.extract(zipOf("mimetype" to "application/epub+zip", "OEBPS/ch1.xhtml" to "<p>Hi</p>"), target)

        assertEquals("application/epub+zip", File(target, "mimetype").readText())
        assertEquals("<p>Hi</p>", File(target, "OEBPS/ch1.xhtml").readText())
    }

    @Test
    fun refusesEntriesThatEscapeTheTargetFolder() {
        val target = File(temporaryFolder.root, "book")

        try {
            EpubExtractor.extract(zipOf("../evil.txt" to "gotcha"), target)
            throw AssertionError("Expected an IOException")
        } catch (e: IOException) {
            // expected
        }

        assertFalse(File(temporaryFolder.root, "evil.txt").exists())
    }
}
