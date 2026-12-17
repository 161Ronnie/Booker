package com.booker.domain.model

enum class BookFormat {
    PDF,
    EPUB;

    companion object {
        fun fromName(name: String?): BookFormat = entries.firstOrNull { it.name == name } ?: PDF
    }
}

enum class ReadingStatus {
    WANT_TO_READ,
    READING,
    COMPLETED;

    companion object {
        fun fromName(name: String?): ReadingStatus = entries.firstOrNull { it.name == name } ?: WANT_TO_READ
    }
}

/**
 * A book in the user's library.
 *
 * [filePath] is the PDF file, or the folder that holds the unpacked EPUB.
 * [position] is the page (PDF) or chapter (EPUB), counted from 0; [positionOffset] is how far
 * the reader has scrolled inside that chapter (0..1, EPUB only).
 */
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val format: BookFormat,
    val filePath: String,
    val coverPath: String?,
    /** Number of pages (PDF) or chapters (EPUB). */
    val totalUnits: Int,
    val addedAtMillis: Long,
    val status: ReadingStatus,
    val isFavorite: Boolean,
    val position: Int,
    val positionOffset: Float,
    /** 0..1 */
    val progressPercent: Float,
    val lastReadAtMillis: Long?,
)
