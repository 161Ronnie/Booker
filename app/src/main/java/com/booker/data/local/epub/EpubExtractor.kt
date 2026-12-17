package com.booker.data.local.epub

import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.zip.ZipInputStream

/** Unpacks an EPUB (a ZIP file) into a folder, refusing anything that looks like an attack. */
object EpubExtractor {

    private const val MAX_ENTRIES = 20_000
    private const val MAX_TOTAL_BYTES = 1L shl 30 // 1 GiB once unpacked: guards against zip bombs

    @Throws(IOException::class)
    fun extract(input: InputStream, targetDir: File) {
        if (!targetDir.exists() && !targetDir.mkdirs()) throw IOException("Cannot create ${targetDir.path}")
        val rootPath = targetDir.canonicalPath + File.separator

        var entryCount = 0
        var totalBytes = 0L
        val buffer = ByteArray(BUFFER_SIZE)

        ZipInputStream(BufferedInputStream(input)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (++entryCount > MAX_ENTRIES) throw IOException("The archive has too many files")

                val outFile = File(targetDir, entry.name)
                // "Zip slip": an entry such as ../../x must never be written outside targetDir.
                if (!outFile.canonicalPath.startsWith(rootPath)) {
                    throw IOException("Unsafe path in archive: ${entry.name}")
                }

                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { output ->
                        var read = zip.read(buffer)
                        while (read != -1) {
                            totalBytes += read
                            if (totalBytes > MAX_TOTAL_BYTES) throw IOException("The archive is too large")
                            output.write(buffer, 0, read)
                            read = zip.read(buffer)
                        }
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
    }

    private const val BUFFER_SIZE = 16 * 1024
}
