package com.booker.data.local.epub

import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EpubParserTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun write(root: File, path: String, content: String) {
        val file = File(root, path)
        file.parentFile?.mkdirs()
        file.writeText(content)
    }

    private fun container(opfPath: String) = """
        <?xml version="1.0"?>
        <container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
          <rootfiles><rootfile full-path="$opfPath" media-type="application/oebps-package+xml"/></rootfiles>
        </container>
    """.trimIndent()

    @Test
    fun parsesEpub3WithNavigationDocument() {
        val root = temporaryFolder.newFolder("epub3")
        write(root, "META-INF/container.xml", container("OEBPS/content.opf"))
        write(
            root, "OEBPS/content.opf",
            """
            <?xml version="1.0"?>
            <package xmlns="http://www.idpf.org/2007/opf" version="3.0">
              <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
                <dc:title>A Small Book</dc:title>
                <dc:creator>Ada Writer</dc:creator>
              </metadata>
              <manifest>
                <item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>
                <item id="c1" href="text/chapter%201.xhtml" media-type="application/xhtml+xml"/>
                <item id="c2" href="text/chapter2.xhtml" media-type="application/xhtml+xml"/>
                <item id="cover" href="images/cover.jpg" media-type="image/jpeg" properties="cover-image"/>
              </manifest>
              <spine>
                <itemref idref="c1"/>
                <itemref idref="c2"/>
              </spine>
            </package>
            """.trimIndent(),
        )
        write(
            root, "OEBPS/nav.xhtml",
            """
            <?xml version="1.0"?>
            <html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
              <body>
                <nav epub:type="toc">
                  <ol>
                    <li><a href="text/chapter%201.xhtml">The Beginning</a></li>
                    <li><a href="text/chapter2.xhtml#part">  The   End </a></li>
                  </ol>
                </nav>
              </body>
            </html>
            """.trimIndent(),
        )

        val epub = EpubParser.parse(root)

        assertEquals("A Small Book", epub.title)
        assertEquals("Ada Writer", epub.author)
        assertEquals(listOf("OEBPS/text/chapter 1.xhtml", "OEBPS/text/chapter2.xhtml"), epub.spineHrefs)
        assertEquals("OEBPS/images/cover.jpg", epub.coverHref)
        assertEquals(
            listOf(EpubTocEntry("The Beginning", 0), EpubTocEntry("The End", 1)),
            epub.toc,
        )
    }

    @Test
    fun parsesEpub2WithNcxAndMetaCover() {
        val root = temporaryFolder.newFolder("epub2")
        write(root, "META-INF/container.xml", container("content.opf"))
        write(
            root, "content.opf",
            """
            <?xml version="1.0"?>
            <package xmlns="http://www.idpf.org/2007/opf" version="2.0">
              <metadata xmlns:dc="http://purl.org/dc/elements/1.1/" xmlns:opf="http://www.idpf.org/2007/opf">
                <dc:title>Old Style</dc:title>
                <meta name="cover" content="coverimg"/>
              </metadata>
              <manifest>
                <item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>
                <item id="coverimg" href="cover.png" media-type="image/png"/>
                <item id="a" href="a.html" media-type="application/xhtml+xml"/>
                <item id="b" href="b.html" media-type="application/xhtml+xml"/>
              </manifest>
              <spine toc="ncx"><itemref idref="a"/><itemref idref="b"/></spine>
            </package>
            """.trimIndent(),
        )
        write(
            root, "toc.ncx",
            """
            <?xml version="1.0"?>
            <ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">
              <navMap>
                <navPoint id="p1"><navLabel><text>First</text></navLabel><content src="a.html"/></navPoint>
                <navPoint id="p2"><navLabel><text>Second</text></navLabel><content src="b.html#x"/></navPoint>
              </navMap>
            </ncx>
            """.trimIndent(),
        )

        val epub = EpubParser.parse(root)

        assertEquals("Old Style", epub.title)
        assertNull(epub.author)
        assertEquals(listOf("a.html", "b.html"), epub.spineHrefs)
        assertEquals("cover.png", epub.coverHref)
        assertEquals(listOf(EpubTocEntry("First", 0), EpubTocEntry("Second", 1)), epub.toc)
    }

    @Test
    fun withoutAToc_everyChapterGetsABlankTitle() {
        val root = temporaryFolder.newFolder("notoc")
        write(root, "META-INF/container.xml", container("content.opf"))
        write(
            root, "content.opf",
            """
            <?xml version="1.0"?>
            <package xmlns="http://www.idpf.org/2007/opf" version="3.0">
              <metadata xmlns:dc="http://purl.org/dc/elements/1.1/"><dc:title>No TOC</dc:title></metadata>
              <manifest>
                <item id="a" href="a.xhtml" media-type="application/xhtml+xml"/>
                <item id="b" href="b.xhtml" media-type="application/xhtml+xml"/>
              </manifest>
              <spine><itemref idref="a"/><itemref idref="b"/></spine>
            </package>
            """.trimIndent(),
        )

        val epub = EpubParser.parse(root)

        assertEquals(listOf(EpubTocEntry("", 0), EpubTocEntry("", 1)), epub.toc)
        assertNull(epub.coverHref)
    }

    @Test(expected = IOException::class)
    fun missingPackageDocument_isAnError() {
        val root = temporaryFolder.newFolder("broken")
        write(root, "META-INF/container.xml", "<container><rootfiles/></container>")

        EpubParser.parse(root)
    }

    @Test
    fun resolvePath_handlesDotsEncodingAndFragments() {
        assertEquals("OEBPS/text/a.xhtml", EpubParser.resolvePath("OEBPS/text", "a.xhtml#frag"))
        assertEquals("OEBPS/a.xhtml", EpubParser.resolvePath("OEBPS/text", "../a.xhtml"))
        assertEquals("a b.xhtml", EpubParser.resolvePath("", "a%20b.xhtml"))
        assertEquals("a+b.xhtml", EpubParser.resolvePath("", "a+b.xhtml"))
        // Cannot climb out of the book.
        assertEquals("secret.txt", EpubParser.resolvePath("", "../../secret.txt"))
        assertTrue(EpubParser.resolvePath("x", "/y/z.html").endsWith("y/z.html"))
    }
}
