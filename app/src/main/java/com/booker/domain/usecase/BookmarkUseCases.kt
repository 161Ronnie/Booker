package com.booker.domain.usecase

import com.booker.domain.model.Bookmark
import com.booker.domain.repository.BookmarkRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveBookmarksUseCase @Inject constructor(private val repository: BookmarkRepository) {
    operator fun invoke(bookId: String): Flow<List<Bookmark>> = repository.observeBookmarks(bookId)
}

class ToggleBookmarkUseCase @Inject constructor(private val repository: BookmarkRepository) {
    suspend operator fun invoke(bookId: String, position: Int, offset: Float, label: String) =
        repository.toggleBookmark(bookId, position, offset, label)
}

class DeleteBookmarkUseCase @Inject constructor(private val repository: BookmarkRepository) {
    suspend operator fun invoke(bookmarkId: String) = repository.deleteBookmark(bookmarkId)
}
