package com.booker.data.local.pdf

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.Closeable
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * A PDF opened with Android's built-in PdfRenderer (no extra library).
 * PdfRenderer allows only one page to be open at a time, so every call takes a lock.
 */
class PdfDocument private constructor(
    private val descriptor: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    private val ioDispatcher: CoroutineDispatcher,
) : Closeable {

    val pageCount: Int = renderer.pageCount

    private val lock = Mutex()

    /**
     * Renders page [pageIndex] (from 0) about [targetWidthPx] wide on a white background. The size
     * is capped so a heavily zoomed page can't exhaust memory.
     */
    suspend fun renderPage(pageIndex: Int, targetWidthPx: Int): Bitmap = lock.withLock {
        withContext(ioDispatcher) {
            val page = renderer.openPage(pageIndex)
            try {
                var width = targetWidthPx.coerceIn(1, MAX_RENDER_WIDTH_PX)
                var height = (width.toFloat() * page.height / page.width).roundToInt().coerceAtLeast(1)
                if (height > MAX_RENDER_HEIGHT_PX) {
                    width = (width.toFloat() * MAX_RENDER_HEIGHT_PX / height).roundToInt().coerceAtLeast(1)
                    height = MAX_RENDER_HEIGHT_PX
                }
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            } finally {
                page.close()
            }
        }
    }

    /** Waits for any page that is still rendering, then releases the file. Call off the main thread. */
    override fun close() {
        runBlocking {
            lock.withLock {
                renderer.close()
                descriptor.close()
            }
        }
    }

    companion object {
        private const val MAX_RENDER_WIDTH_PX = 2400
        private const val MAX_RENDER_HEIGHT_PX = 4000

        /**
         * Opens [file]. Throws SecurityException for a password-protected PDF and IOException for a
         * damaged one.
         */
        fun open(file: File, ioDispatcher: CoroutineDispatcher): PdfDocument {
            val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            try {
                return PdfDocument(descriptor, PdfRenderer(descriptor), ioDispatcher)
            } catch (e: Exception) {
                descriptor.close()
                throw e
            }
        }
    }
}
