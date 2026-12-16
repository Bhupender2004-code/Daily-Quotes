package com.example

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.QuoteRepository
import com.example.data.local.AppDatabase
import com.example.data.preferences.ThemePreferencesStore
import com.example.ui.DailyQuotesUiState
import com.example.ui.QuoteDisplayState
import com.example.ui.QuoteViewModel
import com.example.ui.screens.DailyQuotesScreen
import com.example.ui.theme.DailyQuotesTheme
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EmptyCatalogAndRestartRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun emptyCatalog_displaysFallbackAndDisablesNewQuoteButton() {
    composeTestRule.setContent {
      DailyQuotesTheme(darkTheme = true) {
        DailyQuotesScreen(
          uiState = DailyQuotesUiState(displayState = QuoteDisplayState.EmptyCatalog),
          isDarkTheme = true,
          snackbarHostState = SnackbarHostState(),
          onNewQuoteClick = {},
          onCopyQuoteClick = {},
          onShareQuoteClick = {},
          onToggleFavouriteClick = {},
          onOpenFavouritesClick = {},
          onToggleThemeClick = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("empty_catalog_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("new_quote_button").assertIsNotEnabled()
  }

  @Test
  fun viewModel_persistsFavouritesAcrossNewViewModelInstance() {
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val db =
        Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
          .allowMainThreadQueries()
          .build()
      val prefsFile = File(context.filesDir, "test_prefs_${System.nanoTime()}.preferences_pb")
      val dataStore = PreferenceDataStoreFactory.create(produceFile = { prefsFile })
      val themeStore = ThemePreferencesStore(dataStore)

      val repo1 = QuoteRepository(db.favouriteQuoteDao())
      val vm1 = QuoteViewModel(repo1, themeStore)
      val initialQuote = (vm1.uiState.value.displayState as QuoteDisplayState.Available).quote
      repo1.toggleFavourite(initialQuote)

      val repo2 = QuoteRepository(db.favouriteQuoteDao())
      val saved = repo2.favouriteQuotes.first()
      assertEquals(1, saved.size)
      assertEquals(initialQuote.id, saved.first().id)

      db.close()
      prefsFile.delete()
    }
  }
}
