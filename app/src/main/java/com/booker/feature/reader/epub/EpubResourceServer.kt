package com.booker.feature.reader.epub

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream

/** MIME type for a file inside an EPUB. Chapters are served as HTML so slightly invalid XHTML still renders. */
internal fun mimeTypeFor(fileName: String): String =
    when (fileName.substringAfterLast('.', "").lowercase()) {
        "xhtml", "html", "htm", "xht" -> "text/html"
        "css" -> "text/css"
        "js" -> "application/javascript"
        "xml", "ncx", "opf" -> "text/xml"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        "svg" -> "image/svg+xml"
        "ttf" -> "font/ttf"
        "otf" -> "font/otf"
        "woff" -> "font/woff"
        "woff2" -> "font/woff2"
        else -> "application/octet-stream"
    }

private fun isTextMime(mime: String): Boolean =
    mime.startsWith("text/") || mime == "application/javascript" || mime == "image/svg+xml"

/**
 * Answers every WebView request from the unpacked book on disk, so the book never touches the
 * network and can't read anything outside its own folder.
 */
class EpubResourceServer(rootDir: File) {

    private val root: File = rootDir.canonicalFile

    fun serve(uri: Uri): WebResourceResponse {
        if (uri.host != HOST) return notFound()
        val relativePath = uri.path?.trimStart('/') ?: return notFound()

        val file = File(root, relativePath).canonicalFile
        // Refuse "../" tricks: only files inside the book's folder are served.
        if (!file.path.startsWith(root.path + File.separator) || !file.isFile) return notFound()

        val mime = mimeTypeFor(file.name)
        return WebResourceResponse(mime, if (isTextMime(mime)) "UTF-8" else null, FileInputStream(file))
    }

    private fun notFound() = WebResourceResponse(
        "text/plain",
        "UTF-8",
        404,
        "Not Found",
        emptyMap(),
        ByteArrayInputStream(ByteArray(0)),
    )

    companion object {
        /** A made-up host: nothing is ever fetched from it, every request is answered locally. */
        const val HOST = "appassets.booker.local"

        /** The address of a chapter, given its path inside the unpacked book. */
        fun urlFor(relativePath: String): String =
            "https://$HOST/" + relativePath.split('/').joinToString("/") { Uri.encode(it) }

        /** The decoded path of a page address, used to tell which chapter the WebView is showing. */
        fun pathOf(url: String): String? = Uri.parse(url).path
    }
}
