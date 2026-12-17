package com.booker.feature.reader.pdf

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.booker.R
import com.booker.core.ui.theme.ReaderTheme
import com.booker.core.ui.theme.palette
import com.booker.core.ui.theme.toReaderTheme
import com.booker.feature.reader.ReaderError
import com.booker.feature.reader.common.BookmarksSheet
import com.booker.feature.reader.common.ReaderSettingsSheet
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

private const val MIN_ZOOM = 1f
private const val MAX_ZOOM = 4f
private const val ZOOM_STEP = 0.5f
private const val MAX_RENDER_BUCKET = 4
private const val TAP_ZONE_FRACTION = 0.28f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfReaderScreen(
    onBack: () -> Unit,
    viewModel: PdfReaderViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val readerTheme = preferences.theme.toReaderTheme(isSystemInDarkTheme())
    val palette = readerTheme.palette()

    var scale by remember { mutableFloatStateOf(MIN_ZOOM) }
    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    val isBookmarked = state.bookmarks.any { it.position == state.currentPage }

    Scaffold(
        containerColor = palette.background,
        topBar = {
            TopAppBar(
                title = { Text(text = state.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleBookmark, enabled = state.pageCount > 0) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(
                                if (isBookmarked) R.string.bookmark_remove else R.string.bookmark_add,
                            ),
                        )
                    }
                    IconButton(onClick = { showBookmarks = true }) {
                        Icon(Icons.Outlined.Bookmarks, contentDescription = stringResource(R.string.bookmarks_title))
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Outlined.Palette, contentDescription = stringResource(R.string.reader_settings_title))
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            if (state.isCompleted) R.string.mark_as_reading else R.string.mark_as_completed,
                                        ),
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    viewModel.toggleCompleted()
                                },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.background,
                    titleContentColor = palette.text,
                    navigationIconContentColor = palette.text,
                    actionIconContentColor = palette.text,
                ),
            )
        },
        bottomBar = {
            if (state.pageCount > 0) {
                PdfBottomBar(
                    page = state.currentPage,
                    pageCount = state.pageCount,
                    background = palette.background,
                    content = palette.text,
                    onGoToPage = viewModel::goToPage,
                    onZoomIn = { scale = (scale + ZOOM_STEP).coerceAtMost(MAX_ZOOM) },
                    onZoomOut = { scale = (scale - ZOOM_STEP).coerceAtLeast(MIN_ZOOM) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                state.error != null -> Text(
                    text = stringResource(
                        if (state.error == ReaderError.NOT_FOUND) R.string.reader_error_not_found else R.string.reader_error_unreadable,
                    ),
                    color = palette.text,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                )
                else -> PdfPageViewer(
                    page = state.currentPage,
                    pageCount = state.pageCount,
                    scale = scale,
                    onScaleChange = { scale = it },
                    renderPage = viewModel::renderPage,
                    colorFilter = readerTheme.pageColorFilter(),
                    background = palette.background,
                    onPrevious = { viewModel.goToPage(state.currentPage - 1) },
                    onNext = { viewModel.goToPage(state.currentPage + 1) },
                )
            }
        }
    }

    if (showBookmarks) {
        BookmarksSheet(
            bookmarks = state.bookmarks,
            labelFor = { bookmark -> stringResource(R.string.reader_page_number, bookmark.position + 1) },
            onOpen = { bookmark ->
                showBookmarks = false
                viewModel.goToPage(bookmark.position)
            },
            onDelete = viewModel::deleteBookmark,
            onDismiss = { showBookmarks = false },
        )
    }
    if (showSettings) {
        ReaderSettingsSheet(
            preferences = preferences,
            showTextOptions = false,
            onPreferencesChange = viewModel::onPreferencesChange,
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
private fun PdfBottomBar(
    page: Int,
    pageCount: Int,
    background: Color,
    content: Color,
    onGoToPage: (Int) -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
) {
    Surface(color = background, contentColor = content) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 8.dp),
        ) {
            if (pageCount > 1) {
                var sliderValue by remember(page) { mutableFloatStateOf(page.toFloat()) }
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = { onGoToPage(sliderValue.roundToInt()) },
                    valueRange = 0f..(pageCount - 1).toFloat(),
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = { onGoToPage(page - 1) }, enabled = page > 0) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.reader_previous_page))
                }
                Text(
                    text = stringResource(R.string.reader_page_of, page + 1, pageCount),
                    style = MaterialTheme.typography.bodyLarge,
                )
                IconButton(onClick = { onGoToPage(page + 1) }, enabled = page < pageCount - 1) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.reader_next_page))
                }
                IconButton(onClick = onZoomOut) {
                    Icon(Icons.Outlined.ZoomOut, contentDescription = stringResource(R.string.reader_zoom_out))
                }
                IconButton(onClick = onZoomIn) {
                    Icon(Icons.Outlined.ZoomIn, contentDescription = stringResource(R.string.reader_zoom_in))
                }
            }
        }
    }
}

private class RenderedPage(val page: Int, val bitmap: ImageBitmap)

/**
 * One PDF page, fitted to the screen. Pinch or use the zoom buttons to zoom, drag to pan, and tap the
 * left or right edge of the screen to turn the page. The page is re-rendered at a higher resolution
 * when you zoom in, so text stays sharp.
 */
@Composable
private fun PdfPageViewer(
    page: Int,
    pageCount: Int,
    scale: Float,
    onScaleChange: (Float) -> Unit,
    renderPage: suspend (page: Int, widthPx: Int) -> Bitmap?,
    colorFilter: ColorFilter?,
    background: Color,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .clipToBounds(),
    ) {
        val viewportWidthPx = constraints.maxWidth
        val viewportHeightPx = constraints.maxHeight

        var offset by remember { mutableStateOf(Offset.Zero) }
        var imageSize by remember { mutableStateOf(IntSize.Zero) }
        var rendered by remember { mutableStateOf<RenderedPage?>(null) }

        val latestScale by rememberUpdatedState(scale)
        val latestOnScaleChange by rememberUpdatedState(onScaleChange)
        val latestOnPrevious by rememberUpdatedState(onPrevious)
        val latestOnNext by rememberUpdatedState(onNext)
        val viewport by rememberUpdatedState(IntSize(viewportWidthPx, viewportHeightPx))

        // Render at a resolution that matches the zoom level, in whole steps so we don't re-render constantly.
        val renderBucket = ceil(scale).toInt().coerceIn(1, MAX_RENDER_BUCKET)
        LaunchedEffect(page, renderBucket, viewportWidthPx) {
            val bitmap = renderPage(page, viewportWidthPx * renderBucket)
            if (bitmap != null) rendered = RenderedPage(page, bitmap.asImageBitmap())
        }
        LaunchedEffect(page) { offset = Offset.Zero }
        LaunchedEffect(scale) { offset = clampOffset(offset, scale, imageSize, viewport) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        // Edge taps turn the page; they are ignored while zoomed in, where you are panning.
                        if (latestScale <= 1.05f) {
                            when {
                                tap.x < size.width * TAP_ZONE_FRACTION -> latestOnPrevious()
                                tap.x > size.width * (1f - TAP_ZONE_FRACTION) -> latestOnNext()
                            }
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val newScale = (latestScale * zoomChange).coerceIn(MIN_ZOOM, MAX_ZOOM)
                        latestOnScaleChange(newScale)
                        offset = clampOffset(offset + pan, newScale, imageSize, viewport)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            val current = rendered?.takeIf { it.page == page }
            if (current == null) {
                CircularProgressIndicator()
            } else {
                Image(
                    bitmap = current.bitmap,
                    contentDescription = stringResource(R.string.reader_page_of, page + 1, pageCount),
                    contentScale = ContentScale.FillBounds,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .aspectRatio(current.bitmap.width.toFloat() / current.bitmap.height)
                        .onSizeChanged { imageSize = it }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        },
                )
            }
        }
    }
}

/** Keeps a zoomed page from being dragged off the screen. */
private fun clampOffset(offset: Offset, scale: Float, content: IntSize, viewport: IntSize): Offset {
    val maxX = max(0f, (content.width * scale - viewport.width) / 2f)
    val maxY = max(0f, (content.height * scale - viewport.height) / 2f)
    return Offset(offset.x.coerceIn(-maxX, maxX), offset.y.coerceIn(-maxY, maxY))
}

/** PDF pages are always white, so the Dark and Sepia themes are applied as a colour filter. */
private fun ReaderTheme.pageColorFilter(): ColorFilter? = when (this) {
    ReaderTheme.LIGHT -> null
    ReaderTheme.DARK -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                -0.85f, 0f, 0f, 0f, 230f,
                0f, -0.85f, 0f, 0f, 230f,
                0f, 0f, -0.85f, 0f, 230f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
    ReaderTheme.SEPIA -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0.393f, 0.769f, 0.189f, 0f, 0f,
                0.349f, 0.686f, 0.168f, 0f, 0f,
                0.272f, 0.534f, 0.131f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
}
