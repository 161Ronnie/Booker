package com.booker.data.repository

import com.booker.data.local.db.BookmarkDao
import com.booker.data.local.db.BookmarkEntity
import com.booker.data.local.db.toDomain
import com.booker.domain.model.Bookmark
import com.booker.domain.repository.AuthRepository
import com.booker.domain.repository.BookmarkRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class BookmarkRepositoryImpl @Inject constructor(
    private val bookmarkDao: BookmarkDao,
    private val authRepository: AuthRepository,
) : BookmarkRepository {

    override fun observeBookmarks(bookId: String): Flow<List<Bookmark>> =
        bookmarkDao.observeForBook(bookId).map { list -> list.map { it.toDomain() } }

    override suspend fun toggleBookmark(bookId: String, position: Int, offset: Float, label: String) {
        if (bookmarkDao.countAt(bookId, position) > 0) {
            bookmarkDao.deleteAt(bookId, position)
            return
        }
        val userId = authRepository.observeAuthState().first()?.uid ?: return
        bookmarkDao.insert(
            BookmarkEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                bookId = bookId,
                position = position,
                positionOffset = offset.coerceIn(0f, 1f),
                label = label,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun deleteBookmark(bookmarkId: String) {
        bookmarkDao.deleteById(bookmarkId)
    }
}
