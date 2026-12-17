package com.booker.domain.model

/** A saved place in a book: a page (PDF) or a chapter and scroll position (EPUB). */
data class Bookmark(
    val id: String,
    val bookId: String,
    val position: Int,
    val positionOffset: Float,
    /** Chapter title for EPUB bookmarks; blank for PDF (the UI shows "Page N"). */
    val label: String,
    val createdAtMillis: Long,
)
