package com.booker.domain.repository

import android.net.Uri
import com.booker.domain.model.Book
import com.booker.domain.model.ReadingStatus
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeLibrary(): Flow<List<Book>>
    fun observeContinueReading(limit: Int): Flow<List<Book>>
    fun observeBook(bookId: String): Flow<Book?>

    /** Copies a PDF or EPUB chosen by the user into the app's private storage and adds it to the library. */
    suspend fun importBook(uri: Uri): Result<Book>

    suspend fun deleteBook(bookId: String)
    suspend fun saveProgress(bookId: String, position: Int, offset: Float, percent: Float)
    suspend fun setStatus(bookId: String, status: ReadingStatus)
    suspend fun setFavorite(bookId: String, isFavorite: Boolean)
}
