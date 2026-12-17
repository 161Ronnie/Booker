package com.booker.feature.reader.epub

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.core.common.IoDispatcher
import com.booker.data.local.epub.EpubParser
import com.booker.data.local.epub.EpubTocEntry
import com.booker.domain.model.Bookmark
import com.booker.domain.model.ReadingPreferences
import com.booker.domain.model.ReadingStatus
import com.booker.domain.usecase.DeleteBookmarkUseCase
import com.booker.domain.usecase.ObserveBookUseCase
import com.booker.domain.usecase.ObserveBookmarksUseCase
import com.booker.domain.usecase.ObserveReadingPreferencesUseCase
import com.booker.domain.usecase.SaveReadingProgressUseCase
import com.booker.domain.usecase.SetBookStatusUseCase
import com.booker.domain.usecase.ToggleBookmarkUseCase
import com.booker.domain.usecase.UpdateReadingPreferencesUseCase
import com.booker.feature.reader.ReaderError
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class EpubReaderUiState(
    val isLoading: Boolean = true,
    val error: ReaderError? = null,
    val title: String = "",
    /** The folder holding the unpacked book. */
    val rootPath: String? = null,
    val chapterCount: Int = 0,
    /** The chapter being read, counted from 0. */
    val currentIndex: Int = 0,
    val chapterUrl: String? = null,
    /** Where to scroll to when [chapterUrl] is loaded (0..1). */
    val restoreOffset: Float = 0f,
    val toc: List<EpubTocEntry> = emptyList(),
    val bookmarks: List<Bookmark> = emptyList(),
    val isCompleted: Boolean = false,
)

@HiltViewModel
class EpubReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeBook: ObserveBookUseCase,
    private val saveProgress: SaveReadingProgressUseCase,
    private val observeBookmarks: ObserveBookmarksUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val deleteBookmarkUseCase: DeleteBookmarkUseCase,
    private val setBookStatus: SetBookStatusUseCase,
    observeReadingPreferences: ObserveReadingPreferencesUseCase,
    private val updateReadingPreferences: UpdateReadingPreferencesUseCase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val bookId: String = checkNotNull(savedStateHandle.get<String>("bookId"))

    private val _uiState = MutableStateFlow(EpubReaderUiState())
    val uiState: StateFlow<EpubReaderUiState> = _uiState.asStateFlow()

    val preferences: StateFlow<ReadingPreferences> = observeReadingPreferences().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ReadingPreferences(),
    )

    private var spineHrefs: List<String> = emptyList()
    private var spineIndexByPath: Map<String, Int> = emptyMap()

    /** How far the reader has scrolled in the current chapter; kept outside the UI state so scrolling doesn't recompose. */
    private var currentOffset = 0f

    init {
        viewModelScope.launch { open() }
    }

    private suspend fun open() {
        val book = observeBook(bookId).first()
        if (book == null) {
            _uiState.update { it.copy(isLoading = false, error = ReaderError.NOT_FOUND) }
            return
        }

        val epub = try {
            withContext(ioDispatcher) { EpubParser.parse(File(book.filePath)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        if (epub == null || epub.spineHrefs.isEmpty()) {
            _uiState.update { it.copy(isLoading = false, error = ReaderError.UNREADABLE) }
            return
        }

        spineHrefs = epub.spineHrefs
        spineIndexByPath = epub.spineHrefs.withIndex().associate { (index, href) -> "/$href" to index }

        val startIndex = book.position.coerceIn(0, spineHrefs.lastIndex)
        currentOffset = book.positionOffset
        _uiState.update {
            it.copy(
                isLoading = false,
                title = book.title,
                rootPath = book.filePath,
                chapterCount = spineHrefs.size,
                currentIndex = startIndex,
                chapterUrl = EpubResourceServer.urlFor(spineHrefs[startIndex]),
                restoreOffset = book.positionOffset,
                toc = epub.toc,
            )
        }

        viewModelScope.launch {
            observeBook(bookId).collect { latest ->
                _uiState.update { it.copy(isCompleted = latest?.status == ReadingStatus.COMPLETED) }
            }
        }
        viewModelScope.launch {
            observeBookmarks(bookId).collect { list -> _uiState.update { it.copy(bookmarks = list) } }
        }
    }

    fun goToChapter(index: Int, offset: Float = 0f) {
        if (spineHrefs.isEmpty()) return
        val target = index.coerceIn(0, spineHrefs.lastIndex)
        currentOffset = offset
        _uiState.update {
            it.copy(
                currentIndex = target,
                chapterUrl = EpubResourceServer.urlFor(spineHrefs[target]),
                restoreOffset = offset,
            )
        }
        persistProgress()
    }

    fun nextChapter() = goToChapter(_uiState.value.currentIndex + 1)

    fun previousChapter() = goToChapter(_uiState.value.currentIndex - 1)

    /** The WebView finished a page. If the reader followed a link to another chapter, follow along. */
    fun onPageFinished(url: String) {
        val path = EpubResourceServer.pathOf(url) ?: return
        val index = spineIndexByPath[path] ?: return
        if (index != _uiState.value.currentIndex) {
            currentOffset = 0f
            _uiState.update {
                it.copy(
                    currentIndex = index,
                    chapterUrl = EpubResourceServer.urlFor(spineHrefs[index]),
                    restoreOffset = 0f,
                )
            }
            persistProgress()
        }
    }

    fun onOffsetChanged(offset: Float) {
        currentOffset = offset
        persistProgress()
    }

    private fun persistProgress() {
        val state = _uiState.value
        if (state.chapterCount == 0) return
        val index = state.currentIndex
        val offset = currentOffset
        val percent = (index + offset) / state.chapterCount
        viewModelScope.launch { saveProgress(bookId, index, offset, percent) }
    }

    fun toggleBookmark() {
        val state = _uiState.value
        val label = state.toc.lastOrNull { it.spineIndex <= state.currentIndex }?.title.orEmpty()
        viewModelScope.launch { toggleBookmarkUseCase(bookId, state.currentIndex, currentOffset, label) }
    }

    fun deleteBookmark(bookmark: Bookmark) {
        viewModelScope.launch { deleteBookmarkUseCase(bookmark.id) }
    }

    fun toggleCompleted() {
        val newStatus = if (_uiState.value.isCompleted) ReadingStatus.READING else ReadingStatus.COMPLETED
        viewModelScope.launch { setBookStatus(bookId, newStatus) }
    }

    fun onPreferencesChange(preferences: ReadingPreferences) {
        viewModelScope.launch { updateReadingPreferences(preferences) }
    }
}
