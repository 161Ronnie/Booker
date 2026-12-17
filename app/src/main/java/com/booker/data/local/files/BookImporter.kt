package com.booker.data.local.files

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import com.booker.core.common.IoDispatcher
import com.booker.data.local.epub.EpubExtractor
import com.booker.data.local.epub.EpubParser
import com.booker.data.local.pdf.PdfDocument
import com.booker.domain.model.Book
import com.booker.domain.model.BookFormat
import com.booker.domain.model.ImportError
import com.booker.domain.model.ImportException
import com.booker.domain.model.ReadingStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Picks a format from the MIME type, falling back to the file extension. Null if it isn't a PDF or EPUB. */
internal fun detectBookFormat(mimeType: String?, fileName: String?): BookFormat? {
    val extension = fileName?.substringAfterLast('.', "")?.lowercase().orEmpty()
    return when {
        mimeType == "application/pdf" || extension == "pdf" -> BookFormat.PDF
        mimeType == "application/epub+zip" || extension == "epub" -> BookFormat.EPUB
        else -> null
    }
}

/** "my_great_book.pdf" becomes "my great book". */
internal fun titleFromFileName(fileName: String?): String =
    fileName?.substringBeforeLast('.')?.replace('_', ' ')?.trim().orEmpty().ifBlank { "Untitled" }

/**
 * Copies a PDF/EPUB the user picked into app-private storage, reads its title, page or chapter count
 * and cover, and returns the new [Book]. Nothing is left behind if the import fails.
 */
@Singleton
class BookImporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val storage: BookStorage,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun import(uri: Uri): Book = withContext(ioDispatcher) {
        val displayName = queryDisplayName(uri)
        val format = detectBookFormat(context.contentResolver.getType(uri), displayName)
            ?: throw ImportException(ImportError.UNSUPPORTED_FORMAT)

        val id = UUID.randomUUID().toString()
        val directory = storage.bookDir(id)
        try {
            if (!directory.mkdirs()) throw IOException("Cannot create the book folder")
            val fallbackTitle = titleFromFileName(displayName)
            when (format) {
                BookFormat.PDF -> importPdf(uri, id, directory, fallbackTitle)
                BookFormat.EPUB -> importEpub(uri, id, directory, fallbackTitle)
            }
        } catch (e: CancellationException) {
            directory.deleteRecursively()
            throw e
        } catch (e: ImportException) {
            directory.deleteRecursively()
            throw e
        } catch (e: IOException) {
            directory.deleteRecursively()
            val noSpace = e.message.orEmpty().contains("ENOSPC") || e.message.orEmpty().contains("No space", ignoreCase = true)
            throw ImportException(if (noSpace) ImportError.NOT_ENOUGH_SPACE else ImportError.UNREADABLE, e)
        } catch (e: Exception) {
            directory.deleteRecursively()
            throw ImportException(ImportError.UNKNOWN, e)
        }
    }

    private suspend fun importPdf(uri: Uri, id: String, directory: File, fallbackTitle: String): Book {
        val target = File(directory, "book.pdf")
        copyUriTo(uri, target)

        val document = try {
            PdfDocument.open(target, ioDispatcher)
        } catch (e: SecurityException) {
            throw ImportException(ImportError.PASSWORD_PROTECTED, e)
        } catch (e: IOException) {
            throw ImportException(ImportError.UNREADABLE, e)
        }

        document.use { pdf ->
            if (pdf.pageCount <= 0) throw ImportException(ImportError.UNREADABLE)
            val coverPath = try {
                val cover = File(directory, "cover.jpg")
                val bitmap = pdf.renderPage(0, COVER_WIDTH_PX)
                FileOutputStream(cover).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                cover.path
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null // A missing cover is not a reason to refuse the book.
            }
            return newBook(
                id = id,
                title = fallbackTitle,
                author = "",
                format = BookFormat.PDF,
                filePath = target.path,
                coverPath = coverPath,
                totalUnits = pdf.pageCount,
            )
        }
    }

    private fun importEpub(uri: Uri, id: String, directory: File, fallbackTitle: String): Book {
        val extractDir = File(directory, "epub")
        context.contentResolver.openInputStream(uri)?.use { EpubExtractor.extract(it, extractDir) }
            ?: throw IOException("The file could not be opened")

        val epub = try {
            EpubParser.parse(extractDir)
        } catch (e: Exception) {
            throw ImportException(ImportError.UNREADABLE, e)
        }
        if (epub.spineHrefs.isEmpty()) throw ImportException(ImportError.UNREADABLE)

        val coverPath = epub.coverHref?.let { File(extractDir, it) }?.takeIf { it.isFile }?.path
        return newBook(
            id = id,
            title = epub.title ?: fallbackTitle,
            author = epub.author.orEmpty(),
            format = BookFormat.EPUB,
            filePath = extractDir.path,
            coverPath = coverPath,
            totalUnits = epub.spineHrefs.size,
        )
    }

    private fun newBook(
        id: String,
        title: String,
        author: String,
        format: BookFormat,
        filePath: String,
        coverPath: String?,
        totalUnits: Int,
    ) = Book(
        id = id,
        title = title,
        author = author,
        format = format,
        filePath = filePath,
        coverPath = coverPath,
        totalUnits = totalUnits,
        addedAtMillis = System.currentTimeMillis(),
        status = ReadingStatus.WANT_TO_READ,
        isFavorite = false,
        position = 0,
        positionOffset = 0f,
        progressPercent = 0f,
        lastReadAtMillis = null,
    )

    private fun copyUriTo(uri: Uri, target: File) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(target).use { output -> input.copyTo(output) }
        } ?: throw IOException("The file could not be opened")
    }

    private fun queryDisplayName(uri: Uri): String? = try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val COVER_WIDTH_PX = 400
    }
}
