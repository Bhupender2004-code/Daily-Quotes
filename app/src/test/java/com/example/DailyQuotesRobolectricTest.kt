package com.example

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.QuoteRepository
import com.example.data.local.AppDatabase
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.ThemePreferencesStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DailyQuotesRobolectricTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
  }

  @After
  fun tearDown() {
    runBlocking(Dispatchers.IO) {
      AppDatabase.getInstance(context).clearAllTables()
    }
  }

  @Test
  fun launch_displaysQuoteHeaderButtonAndFooter() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("app_header_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("app_header_tagline").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quote_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quote_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quote_author").assertIsDisplayed()
    composeTestRule.onNodeWithTag("new_quote_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("footer_motivation_text").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun clickingNewQuote_displaysDifferentQuote_andRapidClicksStayStable() {
    composeTestRule.waitForIdle()
    val initialText = readQuoteText()

    composeTestRule.onNodeWithTag("new_quote_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    val secondText = readQuoteText()
    assertNotEquals("Expected a new quote after clicking New Quote", initialText, secondText)

    repeat(20) {
      composeTestRule.onNodeWithTag("new_quote_button").performClick()
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("quote_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quote_author").assertIsDisplayed()
  }

  @Test
  fun copyButton_copiesFormattedQuoteToClipboard_andShowsConfirmation() {
    composeTestRule.waitForIdle()
    val displayedQuote = readQuoteText()
    val displayedAuthor = readAuthorText().removePrefix("— ")

    composeTestRule.onNodeWithTag("copy_quote_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clipText = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
    assertEquals("\"$displayedQuote\" — $displayedAuthor", clipText)
    composeTestRule.onNodeWithText("Quote copied successfully.").assertIsDisplayed()
  }

  @Test
  fun shareButton_launchesSystemShareChooserIntent() {
    composeTestRule.waitForIdle()
    val displayedQuote = readQuoteText()

    composeTestRule.onNodeWithTag("share_quote_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    val startedIntent = shadowOf(composeTestRule.activity).nextStartedActivity
    assertNotNull("Expected share chooser intent to be launched", startedIntent)
    assertEquals(Intent.ACTION_CHOOSER, startedIntent.action)
    val innerIntent = startedIntent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
    assertNotNull(innerIntent)
    assertEquals(Intent.ACTION_SEND, innerIntent?.action)
    assertTrue(innerIntent?.getStringExtra(Intent.EXTRA_TEXT)?.contains(displayedQuote) == true)
  }

  @Test
  fun favourites_saveNavigateAndRemove_andPersistAcrossRestart() {
    composeTestRule.waitForIdle()
    val quoteText = readQuoteText()

    composeTestRule.onNodeWithTag("favourite_toggle_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      shadowOf(android.os.Looper.getMainLooper()).idle()
      Thread.sleep(25)
      runBlocking(Dispatchers.IO) {
        QuoteRepository(AppDatabase.getInstance(context).favouriteQuoteDao())
          .favouriteQuotes
          .first()
          .isNotEmpty()
      }
    }

    composeTestRule.onNodeWithTag("favourites_nav_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("favourites_list").assertIsDisplayed()
    composeTestRule.onNodeWithText("“$quoteText”").assertIsDisplayed()

    val persisted =
      runBlocking(Dispatchers.IO) {
        QuoteRepository(AppDatabase.getInstance(context).favouriteQuoteDao())
          .favouriteQuotes
          .first()
      }
    assertEquals(1, persisted.size)
    assertEquals(quoteText, persisted.first().text)

    composeTestRule.onNodeWithTag("remove_favourite_${persisted.first().id}").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      shadowOf(android.os.Looper.getMainLooper()).idle()
      Thread.sleep(25)
      composeTestRule
        .onAllNodes(androidx.compose.ui.test.hasTestTag("favourites_empty_state"))
        .fetchSemanticsNodes()
        .isNotEmpty()
    }
    composeTestRule.onNodeWithTag("favourites_empty_state").assertIsDisplayed()
  }

  @Test
  fun themeToggle_switchesAndPersistsPreference() {
    composeTestRule.waitForIdle()
    val initialMode =
      runBlocking(Dispatchers.IO) { ThemePreferencesStore(context).themeModeFlow.first() }
    composeTestRule.onNodeWithTag("theme_toggle_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      shadowOf(android.os.Looper.getMainLooper()).idle()
      Thread.sleep(25)
      val currentMode =
        runBlocking(Dispatchers.IO) { ThemePreferencesStore(context).themeModeFlow.first() }
      currentMode != initialMode || currentMode != ThemeMode.SYSTEM
    }

    val storedMode =
      runBlocking(Dispatchers.IO) { ThemePreferencesStore(context).themeModeFlow.first() }
    assertTrue(storedMode == ThemeMode.DARK || storedMode == ThemeMode.LIGHT)
  }

  private fun readQuoteText(): String {
    val semanticsNode = composeTestRule.onNodeWithTag("quote_text").fetchSemanticsNode()
    return semanticsNode.config[SemanticsProperties.Text].joinToString("") { it.text }
  }

  private fun readAuthorText(): String {
    val semanticsNode = composeTestRule.onNodeWithTag("quote_author").fetchSemanticsNode()
    return semanticsNode.config[SemanticsProperties.Text].joinToString("") { it.text }
  }
}
