package com.booker.feature.reader.epub

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

/** Lets the screen ask the WebView where the reader currently is (for example when the app is paused). */
class EpubWebViewHandle {
    internal var webView: WebView? = null
    internal var pendingOffset: Float = 0f
    internal var appliedCss: String? = null
    internal var pageReady: Boolean = false
    internal var reportRunnable: Runnable? = null

    /** Reads the scroll position of the current chapter (0..1) and passes it to [callback]. */
    fun requestOffsetReport(callback: (Float) -> Unit) {
        val view = webView ?: return
        if (!pageReady) return
        view.evaluateJavascript(READ_OFFSET_SCRIPT) { result ->
            val value = result?.toFloatOrNull()
            if (value != null && !value.isNaN()) callback(value.coerceIn(0f, 1f))
        }
    }
}

/**
 * Shows one EPUB chapter. [chapterUrl] changes when the reader moves to another chapter; [css] changes
 * when the theme, font size or line spacing change. Both are applied without recreating the WebView.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EpubWebView(
    rootDir: File,
    chapterUrl: String,
    restoreOffset: Float,
    css: String,
    backgroundColor: Color,
    handle: EpubWebViewHandle,
    onPageFinished: (String) -> Unit,
    onOffsetChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestCss by rememberUpdatedState(css)
    val latestOnPageFinished by rememberUpdatedState(onPageFinished)
    val latestOnOffsetChanged by rememberUpdatedState(onOffsetChanged)

    AndroidView(
        modifier = modifier,
        factory = { context ->
            val server = EpubResourceServer(rootDir)
            WebView(context).apply {
                // JavaScript is only used to restyle the page and read the scroll position. The book
                // can't reach the network or the file system: every request is answered by [server].
                settings.javaScriptEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.domStorageEnabled = false
                settings.useWideViewPort = true
                settings.setSupportZoom(false)
                settings.builtInZoomControls = false
                setBackgroundColor(backgroundColor.toArgb())

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest,
                    ): WebResourceResponse = server.serve(request.url)

                    // Links inside the book load normally; links to anywhere else are ignored.
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                        request.url.host != EpubResourceServer.HOST

                    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                        handle.pageReady = false
                        // Hidden until the theme is applied, so there is no flash of unstyled text.
                        view.visibility = View.INVISIBLE
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        if (url == null) return
                        view.tag = EpubResourceServer.pathOf(url)
                        val offset = handle.pendingOffset
                        handle.pendingOffset = 0f
                        handle.appliedCss = latestCss
                        view.evaluateJavascript(buildApplyStyleScript(latestCss, offset)) {
                            view.visibility = View.VISIBLE
                            handle.pageReady = true
                        }
                        latestOnPageFinished(url)
                    }
                }

                // Save the position shortly after the reader stops scrolling.
                val report = Runnable { handle.requestOffsetReport { latestOnOffsetChanged(it) } }
                handle.reportRunnable = report
                setOnScrollChangeListener { view, _, _, _, _ ->
                    view.removeCallbacks(report)
                    view.postDelayed(report, REPORT_DELAY_MS)
                }

                handle.webView = this
            }
        },
        update = { view ->
            val targetPath = EpubResourceServer.pathOf(chapterUrl)
            if (view.tag != targetPath) {
                view.tag = targetPath
                handle.pendingOffset = restoreOffset
                view.loadUrl(chapterUrl)
            } else if (handle.pageReady && handle.appliedCss != css) {
                handle.appliedCss = css
                view.evaluateJavascript(buildApplyStyleScript(css, null), null)
            }
            view.setBackgroundColor(backgroundColor.toArgb())
        },
        onRelease = { view ->
            handle.reportRunnable?.let { view.removeCallbacks(it) }
            handle.webView = null
            view.destroy()
        },
    )
}

private const val REPORT_DELAY_MS = 600L
