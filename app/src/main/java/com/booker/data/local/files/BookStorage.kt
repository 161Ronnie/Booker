package com.booker.data.local.files

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** App-private folder for imported books: filesDir/books/{bookId}/. Other apps can't read it. */
@Singleton
class BookStorage @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val root = File(context.filesDir, "books")

    fun bookDir(bookId: String): File = File(root, bookId)

    fun delete(bookId: String): Boolean = bookDir(bookId).deleteRecursively()
}
