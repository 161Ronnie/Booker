package com.booker.domain.usecase

import android.net.Uri
import com.booker.domain.model.Book
import com.booker.domain.model.ReadingStatus
import com.booker.domain.repository.BookRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveLibraryUseCase @Inject constructor(private val repository: BookRepository) {
    operator fun invoke(): Flow<List<Book>> = repository.observeLibrary()
}

class ObserveContinueReadingUseCase @Inject constructor(private val repository: BookRepository) {
    operator fun invoke(limit: Int = 10): Flow<List<Book>> = repository.observeContinueReading(limit)
}

class ObserveBookUseCase @Inject constructor(private val repository: BookRepository) {
    operator fun invoke(bookId: String): Flow<Book?> = repository.observeBook(bookId)
}

class ImportBookUseCase @Inject constructor(private val repository: BookRepository) {
    suspend operator fun invoke(uri: Uri): Result<Book> = repository.importBook(uri)
}

class DeleteBookUseCase @Inject constructor(private val repository: BookRepository) {
    suspend operator fun invoke(bookId: String) = repository.deleteBook(bookId)
}

class SaveReadingProgressUseCase @Inject constructor(private val repository: BookRepository) {
    suspend operator fun invoke(bookId: String, position: Int, offset: Float, percent: Float) =
        repository.saveProgress(bookId, position, offset, percent)
}

class SetBookStatusUseCase @Inject constructor(private val repository: BookRepository) {
    suspend operator fun invoke(bookId: String, status: ReadingStatus) = repository.setStatus(bookId, status)
}

class SetBookFavoriteUseCase @Inject constructor(private val repository: BookRepository) {
    suspend operator fun invoke(bookId: String, isFavorite: Boolean) = repository.setFavorite(bookId, isFavorite)
}
