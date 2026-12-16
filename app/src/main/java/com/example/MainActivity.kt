package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.preferences.ThemeMode
import com.example.ui.QuoteUiEvent
import com.example.ui.QuoteViewModel
import com.example.ui.screens.DailyQuotesScreen
import com.example.ui.screens.FavouriteQuotesScreen
import com.example.ui.theme.DailyQuotesTheme
import com.example.util.QuoteSharing
import kotlinx.coroutines.launch

object Routes {
  const val DAILY_QUOTES = "daily_quotes"
  const val FAVOURITE_QUOTES = "favourite_quotes"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val application = LocalContext.current.applicationContext as Application
      val quoteViewModel: QuoteViewModel = viewModel(factory = QuoteViewModel.Factory(application))
      DailyQuotesApp(
        viewModel = quoteViewModel,
        onDarkThemeChanged = { isDark ->
          val transparent = Color.Transparent.toArgb()
          enableEdgeToEdge(
            statusBarStyle =
              if (isDark) SystemBarStyle.dark(transparent)
              else SystemBarStyle.light(transparent, transparent),
            navigationBarStyle =
              if (isDark) SystemBarStyle.dark(transparent)
              else SystemBarStyle.light(transparent, transparent),
          )
        },
      )
    }
  }
}

@Composable
fun DailyQuotesApp(
  viewModel: QuoteViewModel,
  onDarkThemeChanged: (Boolean) -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val systemDark = isSystemInDarkTheme()
  val isDarkTheme =
    when (uiState.themeMode) {
      ThemeMode.SYSTEM -> systemDark
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  LaunchedEffect(isDarkTheme) { onDarkThemeChanged(isDarkTheme) }

  DailyQuotesTheme(darkTheme = isDarkTheme) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
      viewModel.events.collect { event ->
        when (event) {
          is QuoteUiEvent.ShowMessage -> {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(context.getString(event.messageResId))
          }
        }
      }
    }

    val handleCopyQuote: (com.example.model.Quote) -> Unit = { quote ->
      val copied = QuoteSharing.copyToClipboard(context, quote)
      val messageRes =
        if (copied) R.string.message_quote_copied else R.string.message_copy_failed
      coroutineScope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(context.getString(messageRes))
      }
    }

    val handleShareQuote: (com.example.model.Quote) -> Unit = { quote ->
      val shared = QuoteSharing.shareQuote(context, quote)
      if (!shared) {
        coroutineScope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(context.getString(R.string.message_share_failed))
        }
      }
    }

    NavHost(
      navController = navController,
      startDestination = Routes.DAILY_QUOTES,
    ) {
      composable(route = Routes.DAILY_QUOTES) {
        DailyQuotesScreen(
          uiState = uiState,
          isDarkTheme = isDarkTheme,
          snackbarHostState = snackbarHostState,
          onNewQuoteClick = viewModel::showNewQuote,
          onCopyQuoteClick = handleCopyQuote,
          onShareQuoteClick = handleShareQuote,
          onToggleFavouriteClick = viewModel::toggleCurrentFavourite,
          onOpenFavouritesClick = {
            navController.navigate(Routes.FAVOURITE_QUOTES) { launchSingleTop = true }
          },
          onToggleThemeClick = { viewModel.toggleTheme(isDarkTheme) },
        )
      }

      composable(route = Routes.FAVOURITE_QUOTES) {
        FavouriteQuotesScreen(
          favourites = uiState.favouriteQuotes,
          isDarkTheme = isDarkTheme,
          snackbarHostState = snackbarHostState,
          onNavigateBack = { navController.popBackStack() },
          onCopyQuoteClick = handleCopyQuote,
          onShareQuoteClick = handleShareQuote,
          onRemoveFavouriteClick = viewModel::removeFavourite,
          onToggleThemeClick = { viewModel.toggleTheme(isDarkTheme) },
        )
      }
    }
  }
}
