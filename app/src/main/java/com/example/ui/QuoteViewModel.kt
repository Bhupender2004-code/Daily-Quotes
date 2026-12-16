package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.QuoteRepository
import com.example.data.local.AppDatabase
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.ThemePreferencesStore
import com.example.model.Quote
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface QuoteDisplayState {
  data class Available(val quote: Quote) : QuoteDisplayState

  data object EmptyCatalog : QuoteDisplayState
}

data class DailyQuotesUiState(
  val displayState: QuoteDisplayState = QuoteDisplayState.EmptyCatalog,
  val isCurrentFavourite: Boolean = false,
  val favouriteQuotes: List<Quote> = emptyList(),
  val favouriteCount: Int = 0,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val quoteChangeCount: Int = 0,
)

sealed interface QuoteUiEvent {
  data class ShowMessage(val messageResId: Int) : QuoteUiEvent
}

class QuoteViewModel(
  private val repository: QuoteRepository,
  private val themePreferencesStore: ThemePreferencesStore,
) : ViewModel() {

  private val currentQuoteFlow = MutableStateFlow(repository.drawInitialQuote())
  private val quoteChangeCountFlow = MutableStateFlow(0)

  private val _events = MutableSharedFlow<QuoteUiEvent>(extraBufferCapacity = 4)
  val events: SharedFlow<QuoteUiEvent> = _events.asSharedFlow()

  val uiState: StateFlow<DailyQuotesUiState> =
    combine(
        currentQuoteFlow,
        repository.favouriteQuotes,
        repository.favouriteIds,
        themePreferencesStore.themeModeFlow,
        quoteChangeCountFlow,
      ) { currentQuote, favourites, favouriteIds, themeMode, changeCount ->
        val displayState =
          if (currentQuote != null) {
            QuoteDisplayState.Available(currentQuote)
          } else {
            QuoteDisplayState.EmptyCatalog
          }
        DailyQuotesUiState(
          displayState = displayState,
          isCurrentFavourite = currentQuote != null && favouriteIds.contains(currentQuote.id),
          favouriteQuotes = favourites,
          favouriteCount = favourites.size,
          themeMode = themeMode,
          quoteChangeCount = changeCount,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue =
          DailyQuotesUiState(
            displayState =
              currentQuoteFlow.value?.let { QuoteDisplayState.Available(it) }
                ?: QuoteDisplayState.EmptyCatalog
          ),
      )

  fun showNewQuote() {
    val previousQuote = currentQuoteFlow.value
    try {
      val nextQuote = repository.drawNextQuote()
      if (nextQuote != null) {
        currentQuoteFlow.value = nextQuote
        quoteChangeCountFlow.value += 1
      } else if (previousQuote != null) {
        currentQuoteFlow.value = previousQuote
      }
    } catch (_: Exception) {
      if (previousQuote != null) {
        currentQuoteFlow.value = previousQuote
      }
    }
  }

  fun toggleCurrentFavourite() {
    val quote = currentQuoteFlow.value ?: return
    viewModelScope.launch {
      try {
        val isNowSaved = repository.toggleFavourite(quote)
        val messageRes =
          if (isNowSaved) com.example.R.string.message_favourite_added
          else com.example.R.string.message_favourite_removed
        _events.tryEmit(QuoteUiEvent.ShowMessage(messageRes))
      } catch (_: Exception) {
        _events.tryEmit(QuoteUiEvent.ShowMessage(com.example.R.string.message_favourite_error))
      }
    }
  }

  fun removeFavourite(quoteId: Int) {
    viewModelScope.launch {
      try {
        repository.removeFavourite(quoteId)
        _events.tryEmit(QuoteUiEvent.ShowMessage(com.example.R.string.message_favourite_removed))
      } catch (_: Exception) {
        _events.tryEmit(QuoteUiEvent.ShowMessage(com.example.R.string.message_favourite_error))
      }
    }
  }

  fun toggleTheme(currentlyDark: Boolean) {
    viewModelScope.launch {
      val targetMode = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
      themePreferencesStore.setThemeMode(targetMode)
    }
  }

  class Factory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      val database = AppDatabase.getInstance(application)
      val repository = QuoteRepository(favouriteQuoteDao = database.favouriteQuoteDao())
      val themeStore = ThemePreferencesStore(application)
      return QuoteViewModel(repository = repository, themePreferencesStore = themeStore) as T
    }
  }
}
