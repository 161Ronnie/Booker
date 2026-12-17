package com.booker.data.repository

import android.net.Uri
import com.booker.core.common.IoDispatcher
import com.booker.data.local.db.BookDao
import com.booker.data.local.db.toDomain
import com.booker.data.local.db.toEntity
import com.booker.data.local.files.BookImporter
import com.booker.data.local.files.BookStorage
import com.booker.domain.model.Book
import com.booker.domain.model.ImportError
import com.booker.domain.model.ImportException
import com.booker.domain.model.ReadingStatus
import com.booker.domain.repository.AuthRepository
import com.booker.domain.repository.BookRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** The library lives in a local Room database. Each row belongs to the account that imported it. */
@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao,
    private val importer: BookImporter,
    private val storage: BookStorage,
    private val authRepository: AuthRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BookRepository {

    private val userId: Flow<String?> = authRepository.observeAuthState()
        .map { it?.uid }
        .distinctUntilChanged()

    override fun observeLibrary(): Flow<List<Book>> = userId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else bookDao.observeAll(uid).map { list -> list.map { it.toDomain() } }
    }

    override fun observeContinueReading(limit: Int): Flow<List<Book>> = userId.flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            bookDao.observeContinueReading(uid, limit).map { list -> list.map { it.toDomain() } }
        }
    }

    override fun observeBook(bookId: String): Flow<Book?> =
        bookDao.observeById(bookId).map { it?.toDomain() }

    override suspend fun importBook(uri: Uri): Result<Book> {
        var importedId: String? = null
        return try {
            val uid = authRepository.observeAuthState().first()?.uid
                ?: throw ImportException(ImportError.NOT_SIGNED_IN)
            val book = importer.import(uri)
            importedId = book.id
            bookDao.insert(book.toEntity(uid))
            Result.success(book)
        } catch (e: CancellationException) {
            importedId?.let { storage.delete(it) }
            throw e
        } catch (e: ImportException) {
            Result.failure(e)
        } catch (e: Exception) {
            importedId?.let { storage.delete(it) }
            Result.failure(ImportException(ImportError.UNKNOWN, e))
        }
    }

    override suspend fun deleteBook(bookId: String) {
        bookDao.deleteById(bookId)
        withContext(ioDispatcher) { storage.delete(bookId) }
    }

    override suspend fun saveProgress(bookId: String, position: Int, offset: Float, percent: Float) {
        bookDao.updateProgress(
            id = bookId,
            position = position.coerceAtLeast(0),
            offset = offset.coerceIn(0f, 1f),
            percent = percent.coerceIn(0f, 1f),
            now = System.currentTimeMillis(),
        )
    }

    override suspend fun setStatus(bookId: String, status: ReadingStatus) {
        bookDao.updateStatus(bookId, status.name)
    }

    override suspend fun setFavorite(bookId: String, isFavorite: Boolean) {
        bookDao.updateFavorite(bookId, isFavorite)
    }
}
