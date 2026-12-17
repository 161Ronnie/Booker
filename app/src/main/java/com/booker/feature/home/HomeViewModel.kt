package com.booker.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.booker.domain.model.AuthState
import com.booker.domain.model.Book
import com.booker.domain.usecase.ObserveAuthStateUseCase
import com.booker.domain.usecase.ObserveContinueReadingUseCase
import com.booker.domain.usecase.ObserveLibraryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val userName: String? = null,
    val continueReading: List<Book> = emptyList(),
    val bookCount: Int = 0,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    observeContinueReading: ObserveContinueReadingUseCase,
    observeLibrary: ObserveLibraryUseCase,
) : ViewModel() {

    private val userName = observeAuthState().map { state ->
        (state as? AuthState.Authenticated)?.user?.displayName?.takeIf { it.isNotBlank() }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        userName,
        observeContinueReading(),
        observeLibrary(),
    ) { name, continueReading, library ->
        HomeUiState(userName = name, continueReading = continueReading, bookCount = library.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
