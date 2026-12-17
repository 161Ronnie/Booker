package com.booker.feature.reader.epub

import java.util.Locale

/** Returns [text] as a quoted JavaScript string literal. */
internal fun jsStringLiteral(text: String): String {
    val builder = StringBuilder(text.length + 2)
    builder.append('"')
    for (char in text) {
        when (char) {
            '\\' -> builder.append("\\\\")
            '"' -> builder.append("\\\"")
            '\n' -> builder.append("\\n")
            '\r' -> builder.append("\\r")
            '<' -> builder.append("\\u003C") // keeps "</style>" or "</script>" from ending the page early
            '\u2028' -> builder.append("\\u2028")
            '\u2029' -> builder.append("\\u2029")
            else -> builder.append(char)
        }
    }
    builder.append('"')
    return builder.toString()
}

/**
 * The stylesheet injected into every chapter so the text follows the reader's theme, font size and
 * line spacing. Colours are CSS hex strings such as "#1D1B16".
 */
internal fun buildReaderCss(
    backgroundHex: String,
    textHex: String,
    linkHex: String,
    fontSizePx: Int,
    lineSpacing: Float,
): String {
    val lineHeight = String.format(Locale.US, "%.2f", lineSpacing)
    return """
        html { background: $backgroundHex !important; }
        body {
          background: $backgroundHex !important;
          color: $textHex !important;
          font-size: ${fontSizePx}px !important;
          line-height: $lineHeight !important;
          font-family: Georgia, 'Noto Serif', serif !important;
          max-width: 42em;
          margin: 0 auto !important;
          padding: 16px 20px 56px 20px !important;
          overflow-wrap: break-word;
          -webkit-text-size-adjust: 100%;
        }
        body * { color: inherit !important; background-color: transparent !important; }
        a, a * { color: $linkHex !important; }
        img, svg, video { max-width: 100% !important; height: auto !important; }
        table { max-width: 100%; }
        pre { white-space: pre-wrap; }
    """.trimIndent()
}

/**
 * Injects [css] into the chapter that is currently loaded. With [restoreOffset] (0..1) it then scrolls
 * to that position in the chapter; with null it keeps the reader at the same relative position, so
 * changing the font size doesn't throw you somewhere else.
 */
internal fun buildApplyStyleScript(css: String, restoreOffset: Float?): String {
    val target = restoreOffset?.let { String.format(Locale.US, "%.5f", it) } ?: "null"
    return """
        (function () {
          var doc = document.documentElement;
          var before = window.scrollY / Math.max(1, doc.scrollHeight - window.innerHeight);
          var head = document.head || doc.appendChild(document.createElement('head'));
          if (!document.querySelector('meta[name=viewport]')) {
            var meta = document.createElement('meta');
            meta.name = 'viewport';
            meta.content = 'width=device-width, initial-scale=1';
            head.appendChild(meta);
          }
          var style = document.getElementById('booker-style');
          if (!style) {
            style = document.createElement('style');
            style.id = 'booker-style';
            head.appendChild(style);
          }
          style.textContent = ${jsStringLiteral(css)};
          var target = $target;
          if (target === null) { target = before; }
          window.scrollTo(0, target * Math.max(0, doc.scrollHeight - window.innerHeight));
        })();
    """.trimIndent()
}

/** Evaluates to how far the reader has scrolled in the chapter, from 0 to 1. */
internal const val READ_OFFSET_SCRIPT =
    "(function () { return window.scrollY / Math.max(1, document.documentElement.scrollHeight - window.innerHeight); })();"
