package com.booker.domain.repository

import com.booker.domain.model.Bookmark
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {
    fun observeBookmarks(bookId: String): Flow<List<Bookmark>>

    /** Adds a bookmark at [position], or removes the existing one there. */
    suspend fun toggleBookmark(bookId: String, position: Int, offset: Float, label: String)

    suspend fun deleteBookmark(bookmarkId: String)
}
