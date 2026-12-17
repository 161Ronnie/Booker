package com.booker.feature.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.domain.model.Book
import com.booker.domain.model.ImportError
import com.booker.domain.model.ReadingStatus
import com.booker.domain.model.toImportError
import com.booker.domain.usecase.DeleteBookUseCase
import com.booker.domain.usecase.ImportBookUseCase
import com.booker.domain.usecase.ObserveLibraryUseCase
import com.booker.domain.usecase.SetBookFavoriteUseCase
import com.booker.domain.usecase.SetBookStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LibraryFilter { ALL, READING, COMPLETED, FAVORITES }

sealed interface LibraryMessage {
    data class Imported(val count: Int) : LibraryMessage
    data class ImportFailed(val error: ImportError) : LibraryMessage
}

data class LibraryUiState(
    val isLoading: Boolean = true,
    val books: List<Book> = emptyList(),
    val totalCount: Int = 0,
    val filter: LibraryFilter = LibraryFilter.ALL,
    val isImporting: Boolean = false,
    val message: LibraryMessage? = null,
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    observeLibrary: ObserveLibraryUseCase,
    private val importBook: ImportBookUseCase,
    private val deleteBook: DeleteBookUseCase,
    private val setBookStatus: SetBookStatusUseCase,
    private val setBookFavorite: SetBookFavoriteUseCase,
) : ViewModel() {

    private data class Local(
        val filter: LibraryFilter = LibraryFilter.ALL,
        val isImporting: Boolean = false,
        val message: LibraryMessage? = null,
    )

    private val local = MutableStateFlow(Local())

    val uiState: StateFlow<LibraryUiState> = combine(observeLibrary(), local) { books, local ->
        LibraryUiState(
            isLoading = false,
            books = books.filter { local.filter.accepts(it) },
            totalCount = books.size,
            filter = local.filter,
            isImporting = local.isImporting,
            message = local.message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun onFilterSelected(filter: LibraryFilter) {
        local.update { it.copy(filter = filter) }
    }

    fun onImportRequested(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            local.update { it.copy(isImporting = true) }
            var imported = 0
            var firstError: ImportError? = null
            for (uri in uris) {
                importBook(uri)
                    .onSuccess { imported++ }
                    .onFailure { error -> if (firstError == null) firstError = error.toImportError() }
            }
            val failure = firstError
            local.update {
                it.copy(
                    isImporting = false,
                    // A failure is more important to show than a partial success.
                    message = if (failure != null) LibraryMessage.ImportFailed(failure) else LibraryMessage.Imported(imported),
                )
            }
        }
    }

    fun onToggleFavorite(book: Book) {
        viewModelScope.launch { setBookFavorite(book.id, !book.isFavorite) }
    }

    fun onSetStatus(book: Book, status: ReadingStatus) {
        viewModelScope.launch { setBookStatus(book.id, status) }
    }

    fun onDelete(book: Book) {
        viewModelScope.launch { deleteBook(book.id) }
    }

    fun onMessageShown() {
        local.update { it.copy(message = null) }
    }

    private fun LibraryFilter.accepts(book: Book): Boolean = when (this) {
        LibraryFilter.ALL -> true
        LibraryFilter.READING -> book.status == ReadingStatus.READING
        LibraryFilter.COMPLETED -> book.status == ReadingStatus.COMPLETED
        LibraryFilter.FAVORITES -> book.isFavorite
    }
}
