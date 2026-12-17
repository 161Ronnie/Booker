package com.booker.feature.reader.epub

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Toc
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.booker.R
import com.booker.core.ui.theme.palette
import com.booker.core.ui.theme.toReaderTheme
import com.booker.feature.reader.ReaderError
import com.booker.feature.reader.common.BookmarksSheet
import com.booker.feature.reader.common.ReaderSettingsSheet
import java.io.File
import java.util.Locale

private fun Int.toCssHex(): String = String.format(Locale.US, "#%06X", this and 0xFFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpubReaderScreen(
    onBack: () -> Unit,
    viewModel: EpubReaderViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val palette = preferences.theme.toReaderTheme(isSystemInDarkTheme()).palette()

    val handle = remember { EpubWebViewHandle() }
    val css = remember(palette, preferences.fontSizeSp, preferences.lineSpacing) {
        buildReaderCss(
            backgroundHex = palette.background.toArgb().toCssHex(),
            textHex = palette.text.toArgb().toCssHex(),
            linkHex = palette.secondaryText.toArgb().toCssHex(),
            fontSizePx = preferences.fontSizeSp,
            lineSpacing = preferences.lineSpacing,
        )
    }

    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showContents by rememberSaveable { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    // Save the reading position whenever the reader leaves the screen.
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        handle.requestOffsetReport(viewModel::onOffsetChanged)
    }

    val isBookmarked = state.bookmarks.any { it.position == state.currentIndex }
    val chapterTitle = state.toc.lastOrNull { it.spineIndex <= state.currentIndex }?.title.orEmpty()
        .ifBlank { stringResource(R.string.reader_chapter_number, state.currentIndex + 1) }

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
                    IconButton(onClick = viewModel::toggleBookmark, enabled = state.chapterCount > 0) {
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
            if (state.chapterCount > 0) {
                Surface(color = palette.background, contentColor = palette.text) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(onClick = viewModel::previousChapter, enabled = state.currentIndex > 0) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.reader_previous_chapter),
                            )
                        }
                        Text(
                            text = stringResource(R.string.reader_chapter_of, state.currentIndex + 1, state.chapterCount),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        IconButton(onClick = { showContents = true }) {
                            Icon(
                                Icons.Outlined.Toc,
                                contentDescription = stringResource(R.string.reader_contents),
                            )
                        }
                        IconButton(
                            onClick = viewModel::nextChapter,
                            enabled = state.currentIndex < state.chapterCount - 1,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.reader_next_chapter),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val rootPath = state.rootPath
            val chapterUrl = state.chapterUrl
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
                rootPath != null && chapterUrl != null -> EpubWebView(
                    rootDir = File(rootPath),
                    chapterUrl = chapterUrl,
                    restoreOffset = state.restoreOffset,
                    css = css,
                    backgroundColor = palette.background,
                    handle = handle,
                    onPageFinished = viewModel::onPageFinished,
                    onOffsetChanged = viewModel::onOffsetChanged,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    if (showContents) {
        ContentsSheet(
            entries = state.toc,
            currentIndex = state.currentIndex,
            onOpen = { entry ->
                showContents = false
                viewModel.goToChapter(entry.spineIndex)
            },
            onDismiss = { showContents = false },
        )
    }
    if (showBookmarks) {
        BookmarksSheet(
            bookmarks = state.bookmarks,
            labelFor = { bookmark ->
                bookmark.label.ifBlank { stringResource(R.string.reader_chapter_number, bookmark.position + 1) }
            },
            onOpen = { bookmark ->
                showBookmarks = false
                viewModel.goToChapter(bookmark.position, bookmark.positionOffset)
            },
            onDelete = viewModel::deleteBookmark,
            onDismiss = { showBookmarks = false },
        )
    }
    if (showSettings) {
        ReaderSettingsSheet(
            preferences = preferences,
            showTextOptions = true,
            onPreferencesChange = viewModel::onPreferencesChange,
            onDismiss = { showSettings = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContentsSheet(
    entries: List<com.booker.data.local.epub.EpubTocEntry>,
    currentIndex: Int,
    onOpen: (com.booker.data.local.epub.EpubTocEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
        ) {
            Text(
                text = stringResource(R.string.reader_contents),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .semantics { heading() },
            )
            LazyColumn {
                itemsIndexed(entries) { position, entry ->
                    val isCurrent = entry.spineIndex == currentIndex
                    Text(
                        text = entry.title.ifBlank { stringResource(R.string.reader_chapter_number, entry.spineIndex + 1) },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(entry) }
                            .padding(vertical = 12.dp),
                    )
                }
            }
        }
    }
}
