package com.booker.feature.reader.pdf

import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.core.common.IoDispatcher
import com.booker.data.local.pdf.PdfDocument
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PdfReaderUiState(
    val isLoading: Boolean = true,
    val error: ReaderError? = null,
    val title: String = "",
    val pageCount: Int = 0,
    /** The page being read, counted from 0. */
    val currentPage: Int = 0,
    val bookmarks: List<Bookmark> = emptyList(),
    val isCompleted: Boolean = false,
)

@HiltViewModel
class PdfReaderViewModel @Inject constructor(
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

    private val _uiState = MutableStateFlow(PdfReaderUiState())
    val uiState: StateFlow<PdfReaderUiState> = _uiState.asStateFlow()

    val preferences: StateFlow<ReadingPreferences> = observeReadingPreferences().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ReadingPreferences(),
    )

    private var document: PdfDocument? = null

    init {
        viewModelScope.launch { open() }
    }

    private suspend fun open() {
        val book = observeBook(bookId).first()
        if (book == null) {
            _uiState.update { it.copy(isLoading = false, error = ReaderError.NOT_FOUND) }
            return
        }

        val opened = try {
            withContext(ioDispatcher) { PdfDocument.open(File(book.filePath), ioDispatcher) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        if (opened == null || opened.pageCount <= 0) {
            opened?.let { closeInBackground(it) }
            _uiState.update { it.copy(isLoading = false, error = ReaderError.UNREADABLE) }
            return
        }

        document = opened
        _uiState.update {
            it.copy(
                isLoading = false,
                title = book.title,
                pageCount = opened.pageCount,
                currentPage = book.position.coerceIn(0, opened.pageCount - 1),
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

    /** Renders a page for display, or null if the document is closed or the page can't be drawn. */
    suspend fun renderPage(page: Int, widthPx: Int): Bitmap? {
        val pdf = document ?: return null
        return try {
            pdf.renderPage(page, widthPx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    fun goToPage(page: Int) {
        val state = _uiState.value
        if (state.pageCount == 0) return
        val target = page.coerceIn(0, state.pageCount - 1)
        if (target == state.currentPage) return

        _uiState.update { it.copy(currentPage = target) }
        viewModelScope.launch {
            saveProgress(bookId, target, 0f, (target + 1f) / state.pageCount)
        }
    }

    fun toggleBookmark() {
        val page = _uiState.value.currentPage
        viewModelScope.launch { toggleBookmarkUseCase(bookId, page, 0f, "") }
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

    override fun onCleared() {
        document?.let { closeInBackground(it) }
        document = null
    }

    /** Closing waits for a page that may still be rendering, so it must not run on the main thread. */
    private fun closeInBackground(pdf: PdfDocument) {
        CoroutineScope(ioDispatcher).launch { pdf.close() }
    }
}
