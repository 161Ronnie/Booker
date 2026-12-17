package com.booker.data.local.epub

import java.io.File
import java.io.IOException
import java.io.StringReader
import java.net.URLDecoder
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource

/** One entry of the table of contents. A blank [title] means "show Chapter N". */
data class EpubTocEntry(val title: String, val spineIndex: Int)

/**
 * What the reader needs from an unpacked EPUB. All paths are relative to the unpacked folder,
 * use "/" and are already percent-decoded.
 */
data class EpubPackage(
    val title: String?,
    val author: String?,
    /** The chapters in reading order. */
    val spineHrefs: List<String>,
    val coverHref: String?,
    val toc: List<EpubTocEntry>,
)

object EpubParser {

    private const val CONTAINER_PATH = "META-INF/container.xml"
    private const val OPS_NAMESPACE = "http://www.idpf.org/2007/ops"

    private data class ManifestItem(
        val id: String,
        val href: String,
        val mediaType: String,
        val properties: List<String>,
    )

    /** Reads the package document of the EPUB unpacked in [rootDir]. Throws IOException if it isn't a usable EPUB. */
    @Throws(IOException::class)
    fun parse(rootDir: File): EpubPackage {
        val container = parseXml(File(rootDir, CONTAINER_PATH))
        val opfPath = container.elements("rootfile").firstOrNull()?.getAttribute("full-path")
            ?.takeIf { it.isNotBlank() }
            ?: throw IOException("The EPUB has no package document")

        val opfRelative = resolvePath("", opfPath)
        val opfDir = opfRelative.substringBeforeLast('/', "")
        val opf = parseXml(File(rootDir, opfRelative))

        val manifest = opf.elements("item").mapNotNull { item ->
            val id = item.getAttribute("id")
            val href = item.getAttribute("href")
            if (id.isBlank() || href.isBlank()) {
                null
            } else {
                ManifestItem(
                    id = id,
                    href = resolvePath(opfDir, href),
                    mediaType = item.getAttribute("media-type"),
                    properties = item.getAttribute("properties").split(' ').filter { it.isNotBlank() },
                )
            }
        }
        val manifestById = manifest.associateBy { it.id }

        val spineItems = opf.elements("itemref")
            .filter { it.getAttribute("linear") != "no" }
            .mapNotNull { manifestById[it.getAttribute("idref")] }
            .filter { it.mediaType == "application/xhtml+xml" || it.mediaType == "text/html" }
        val spineHrefs = spineItems.map { it.href }

        val metaCoverId = opf.elements("meta")
            .firstOrNull { it.getAttribute("name") == "cover" }
            ?.getAttribute("content")
        val coverItem = manifest.firstOrNull { "cover-image" in it.properties }
            ?: metaCoverId?.let { manifestById[it] }
        val coverHref = coverItem?.takeIf { it.mediaType.startsWith("image/") }?.href

        val spineIndexByHref = spineHrefs.withIndex().associate { (index, href) -> href to index }
        val toc = readToc(rootDir, opf, manifest, manifestById, spineIndexByHref)
            .ifEmpty { spineHrefs.indices.map { EpubTocEntry(title = "", spineIndex = it) } }

        return EpubPackage(
            title = opf.elements("title").firstOrNull()?.textContent?.trim()?.takeIf { it.isNotEmpty() },
            author = opf.elements("creator").firstOrNull()?.textContent?.trim()?.takeIf { it.isNotEmpty() },
            spineHrefs = spineHrefs,
            coverHref = coverHref,
            toc = toc,
        )
    }

    private fun readToc(
        rootDir: File,
        opf: Document,
        manifest: List<ManifestItem>,
        manifestById: Map<String, ManifestItem>,
        spineIndexByHref: Map<String, Int>,
    ): List<EpubTocEntry> {
        val entries = try {
            val navItem = manifest.firstOrNull { "nav" in it.properties }
            val ncxId = opf.elements("spine").firstOrNull()?.getAttribute("toc")
            val ncxItem = ncxId?.takeIf { it.isNotBlank() }?.let { manifestById[it] }
            when {
                navItem != null -> readNavDocument(File(rootDir, navItem.href), navItem.href, spineIndexByHref)
                ncxItem != null -> readNcx(File(rootDir, ncxItem.href), ncxItem.href, spineIndexByHref)
                else -> emptyList()
            }
        } catch (e: Exception) {
            // A broken table of contents must not make the book unreadable.
            emptyList()
        }
        // Several entries can point into the same chapter file: keep the first of each.
        return entries.distinctBy { it.spineIndex }
    }

    private fun readNavDocument(file: File, navHref: String, spineIndexByHref: Map<String, Int>): List<EpubTocEntry> {
        val navDir = navHref.substringBeforeLast('/', "")
        val document = parseXml(file)
        val tocNav = document.elements("nav").firstOrNull {
            it.getAttributeNS(OPS_NAMESPACE, "type") == "toc" || it.getAttribute("epub:type") == "toc"
        } ?: document.elements("nav").firstOrNull() ?: return emptyList()

        return tocNav.elements("a").mapNotNull { anchor ->
            val href = anchor.getAttribute("href")
            val index = spineIndexByHref[resolvePath(navDir, href)] ?: return@mapNotNull null
            EpubTocEntry(title = anchor.textContent.normalizeWhitespace(), spineIndex = index)
        }
    }

    private fun readNcx(file: File, ncxHref: String, spineIndexByHref: Map<String, Int>): List<EpubTocEntry> {
        val ncxDir = ncxHref.substringBeforeLast('/', "")
        val document = parseXml(file)
        return document.elements("navPoint").mapNotNull { point ->
            val src = point.elements("content").firstOrNull()?.getAttribute("src") ?: return@mapNotNull null
            val index = spineIndexByHref[resolvePath(ncxDir, src)] ?: return@mapNotNull null
            val label = point.elements("text").firstOrNull()?.textContent.orEmpty()
            EpubTocEntry(title = label.normalizeWhitespace(), spineIndex = index)
        }
    }

    /**
     * Joins [baseDir] and [href], drops any #fragment, resolves "." and "..", and decodes %20 and
     * friends. The result never starts with "/" and cannot climb above the root.
     */
    internal fun resolvePath(baseDir: String, href: String): String {
        val withoutFragment = href.substringBefore('#').substringBefore('?')
        val decoded = try {
            // URLDecoder would turn "+" into a space; in a file path "+" is a real character.
            URLDecoder.decode(withoutFragment.replace("+", "%2B"), "UTF-8")
        } catch (e: IllegalArgumentException) {
            withoutFragment
        }

        val parts = ArrayDeque<String>()
        if (baseDir.isNotEmpty()) baseDir.split('/').forEach { parts.addLast(it) }
        for (segment in decoded.split('/')) {
            when (segment) {
                "", "." -> Unit
                ".." -> if (parts.isNotEmpty()) parts.removeLast()
                else -> parts.addLast(segment)
            }
        }
        return parts.joinToString("/")
    }

    private fun parseXml(file: File): Document {
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val builder = factory.newDocumentBuilder()
        // Never fetch a DTD or any other external resource named inside the book.
        builder.setEntityResolver { _, _ -> InputSource(StringReader("")) }
        return file.inputStream().use { builder.parse(it) }
    }

    /** All descendant elements with this local name, whatever their namespace prefix. */
    private fun Document.elements(localName: String): List<Element> =
        getElementsByTagNameNS("*", localName).toElementList()

    private fun Element.elements(localName: String): List<Element> =
        getElementsByTagNameNS("*", localName).toElementList()

    private fun org.w3c.dom.NodeList.toElementList(): List<Element> =
        (0 until length).mapNotNull { item(it) as? Element }

    private fun String.normalizeWhitespace(): String = trim().replace(Regex("\\s+"), " ")
}
