package com.booker.data.local.files

import com.booker.domain.model.BookFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookImporterHelpersTest {

    @Test
    fun detectsFormatFromMimeType() {
        assertEquals(BookFormat.PDF, detectBookFormat("application/pdf", "whatever"))
        assertEquals(BookFormat.EPUB, detectBookFormat("application/epub+zip", null))
    }

    @Test
    fun fallsBackToTheFileExtension() {
        assertEquals(BookFormat.PDF, detectBookFormat("application/octet-stream", "Report.PDF"))
        assertEquals(BookFormat.EPUB, detectBookFormat(null, "novel.epub"))
    }

    @Test
    fun otherFiles_areNotBooks() {
        assertNull(detectBookFormat("image/png", "photo.png"))
        assertNull(detectBookFormat(null, "notes.txt"))
        assertNull(detectBookFormat(null, null))
    }

    @Test
    fun titleComesFromTheFileName() {
        assertEquals("my great book", titleFromFileName("my_great_book.pdf"))
        assertEquals("Spider-Man", titleFromFileName("Spider-Man.epub"))
        assertEquals("Untitled", titleFromFileName(null))
        assertEquals("Untitled", titleFromFileName(".pdf"))
    }
}
