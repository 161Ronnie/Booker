package com.booker.core.utils

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/** Decodes a Base64 JPEG/PNG (such as a profile avatar) into a bitmap, or null if it is not a valid image. */
fun decodeBase64Image(base64: String): ImageBitmap? = try {
    val bytes = Base64.decode(base64, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
} catch (e: IllegalArgumentException) {
    null
}
