package com.booker.data.local.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.booker.core.common.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class InvalidImageException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Turns a picked photo into a tiny, upright JPEG that is small enough to live inside the Firestore
 * profile document (about 20-40 KB). This is what lets Booker avoid Cloud Storage entirely.
 */
@Singleton
class ProfileImageProcessor @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun toJpeg(uri: Uri): ByteArray = withContext(ioDispatcher) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw InvalidImageException("The file is not a readable image")
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSizeFor(max(bounds.outWidth, bounds.outHeight))
            }
            val decoded = openStream(uri).use { BitmapFactory.decodeStream(it, null, decodeOptions) }
                ?: throw InvalidImageException("The image could not be decoded")

            val prepared = scaleAndRotate(decoded, readRotationDegrees(uri))
            compressWithinLimit(prepared)
        } catch (e: IOException) {
            throw InvalidImageException("The image could not be read", e)
        } catch (e: SecurityException) {
            throw InvalidImageException("No permission to read the image", e)
        }
    }

    private fun openStream(uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri)
            ?: throw InvalidImageException("The image could not be opened")

    /** Largest power of two that keeps the decoded image at least [MAX_DIMENSION_PX] on its long side. */
    private fun sampleSizeFor(longestSide: Int): Int {
        var sampleSize = 1
        while (longestSide / (sampleSize * 2) >= MAX_DIMENSION_PX) {
            sampleSize *= 2
        }
        return sampleSize
    }

    private fun readRotationDegrees(uri: Uri): Int = try {
        openStream(uri).use { stream ->
            when (
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        }
    } catch (e: IOException) {
        0
    }

    private fun scaleAndRotate(source: Bitmap, rotationDegrees: Int): Bitmap {
        val longestSide = max(source.width, source.height)
        val scale = if (longestSide > MAX_DIMENSION_PX) MAX_DIMENSION_PX.toFloat() / longestSide else 1f
        if (scale == 1f && rotationDegrees == 0) return source

        val matrix = Matrix().apply {
            postScale(scale, scale)
            postRotate(rotationDegrees.toFloat())
        }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    /** Lowers the JPEG quality step by step until the result fits [MAX_BYTES]. */
    private fun compressWithinLimit(bitmap: Bitmap): ByteArray {
        var quality = START_QUALITY
        while (quality >= MIN_QUALITY) {
            val bytes = ByteArrayOutputStream().use { output ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) {
                    throw InvalidImageException("The image could not be compressed")
                }
                output.toByteArray()
            }
            if (bytes.size <= MAX_BYTES) return bytes
            quality -= QUALITY_STEP
        }
        throw InvalidImageException("The image is too detailed to store")
    }

    private companion object {
        const val MAX_DIMENSION_PX = 256
        const val MAX_BYTES = 100_000
        const val START_QUALITY = 80
        const val MIN_QUALITY = 40
        const val QUALITY_STEP = 10
    }
}
