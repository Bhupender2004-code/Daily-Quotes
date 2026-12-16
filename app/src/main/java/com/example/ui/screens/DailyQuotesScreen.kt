package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Quote
import com.example.ui.DailyQuotesUiState
import com.example.ui.QuoteDisplayState
import com.example.ui.theme.QuoteBodyTextStyle
import com.example.ui.theme.QuoteMarkTextStyle

@Composable
fun DailyQuotesScreen(
  uiState: DailyQuotesUiState,
  isDarkTheme: Boolean,
  snackbarHostState: SnackbarHostState,
  onNewQuoteClick: () -> Unit,
  onCopyQuoteClick: (Quote) -> Unit,
  onShareQuoteClick: (Quote) -> Unit,
  onToggleFavouriteClick: () -> Unit,
  onOpenFavouritesClick: () -> Unit,
  onToggleThemeClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primaryGlow = MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.14f else 0.08f)
  val secondaryGlow =
    MaterialTheme.colorScheme.secondary.copy(alpha = if (isDarkTheme) 0.10f else 0.07f)
  val backgroundColor = MaterialTheme.colorScheme.background

  var initialRevealVisible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { initialRevealVisible = true }

  Scaffold(
    modifier =
      modifier
        .fillMaxSize()
        .drawBehind {
          drawRect(color = backgroundColor)
          drawRect(
            brush =
              Brush.radialGradient(
                colors = listOf(primaryGlow, backgroundColor.copy(alpha = 0f)),
                center = Offset(size.width * 0.15f, size.height * 0.12f),
                radius = size.maxDimension * 0.65f,
              )
          )
          drawRect(
            brush =
              Brush.radialGradient(
                colors = listOf(secondaryGlow, backgroundColor.copy(alpha = 0f)),
                center = Offset(size.width * 0.88f, size.height * 0.85f),
                radius = size.maxDimension * 0.55f,
              )
          )
        },
    containerColor = androidx.compose.ui.graphics.Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        DailyQuotesHeader(
          favouriteCount = uiState.favouriteCount,
          isDarkTheme = isDarkTheme,
          onOpenFavouritesClick = onOpenFavouritesClick,
          onToggleThemeClick = onToggleThemeClick,
        )

        Spacer(modifier = Modifier.height(24.dp))

        AnimatedVisibility(
          visible = initialRevealVisible,
          enter = fadeIn(animationSpec = tween(durationMillis = 280)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            when (val state = uiState.displayState) {
              is QuoteDisplayState.Available -> {
                QuoteCard(
                  quote = state.quote,
                  isFavourite = uiState.isCurrentFavourite,
                  onToggleFavouriteClick = onToggleFavouriteClick,
                  onCopyQuoteClick = { onCopyQuoteClick(state.quote) },
                  onShareQuoteClick = { onShareQuoteClick(state.quote) },
                )
              }

              QuoteDisplayState.EmptyCatalog -> {
                EmptyCatalogCard()
              }
            }

            Spacer(modifier = Modifier.height(28.dp))

            NewQuoteButton(
              enabled = uiState.displayState is QuoteDisplayState.Available,
              quoteChangeCount = uiState.quoteChangeCount,
              onClick = onNewQuoteClick,
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
          text = stringResource(R.string.footer_motivation),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(bottom = 8.dp).testTag("footer_motivation_text"),
        )
      }
    }
  }
}

@Composable
private fun DailyQuotesHeader(
  favouriteCount: Int,
  isDarkTheme: Boolean,
  onOpenFavouritesClick: () -> Unit,
  onToggleThemeClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.FormatQuote,
            contentDescription = stringResource(R.string.cd_app_logo),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.testTag("app_header_title"),
        )
        Text(
          text = stringResource(R.string.app_tagline),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.testTag("app_header_tagline"),
        )
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onToggleThemeClick,
        modifier = Modifier.testTag("theme_toggle_button"),
      ) {
        Icon(
          imageVector =
            if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
          contentDescription = stringResource(R.string.action_toggle_theme),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }

      IconButton(
        onClick = onOpenFavouritesClick,
        modifier = Modifier.testTag("favourites_nav_button"),
      ) {
        BadgedBox(
          badge = {
            if (favouriteCount > 0) {
              Badge(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ) {
                Text(text = favouriteCount.toString())
              }
            }
          }
        ) {
          Icon(
            imageVector =
              if (favouriteCount > 0) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = stringResource(R.string.action_open_favourites),
            tint =
              if (favouriteCount > 0) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun QuoteCard(
  quote: Quote,
  isFavourite: Boolean,
  onToggleFavouriteClick: () -> Unit,
  onCopyQuoteClick: () -> Unit,
  onShareQuoteClick: () -> Unit,
) {
  val heartColor by
    animateColorAsState(
      targetValue =
        if (isFavourite) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      animationSpec = tween(durationMillis = 200),
      label = "heart_color",
    )

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("quote_card"),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    shadowElevation = 6.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        val quoteMarkDesc = stringResource(R.string.cd_quote_mark)
        Text(
          text = "“",
          style = QuoteMarkTextStyle,
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
          modifier = Modifier.semantics { contentDescription = quoteMarkDesc },
        )

        IconButton(
          onClick = onToggleFavouriteClick,
          modifier = Modifier.testTag("favourite_toggle_button"),
        ) {
          Icon(
            imageVector =
              if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription =
              stringResource(
                if (isFavourite) R.string.action_unfavourite else R.string.action_favourite
              ),
            tint = heartColor,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      AnimatedContent(
        targetState = quote,
        transitionSpec = {
          (fadeIn(animationSpec = tween(240)) +
              slideInVertically(animationSpec = tween(240)) { height -> height / 14 })
            .togetherWith(
              fadeOut(animationSpec = tween(160)) +
                slideOutVertically(animationSpec = tween(160)) { height -> -height / 14 }
            )
        },
        label = "quote_transition",
      ) { displayedQuote ->
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = displayedQuote.text,
            style = QuoteBodyTextStyle,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).testTag("quote_text"),
          )

          Spacer(modifier = Modifier.height(24.dp))

          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outlineVariant,
              thickness = 1.dp,
            )
            Box(
              modifier =
                Modifier
                  .width(40.dp)
                  .height(3.dp)
                  .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                    shape = CircleShape,
                  )
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          Text(
            text = "— ${displayedQuote.author}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("quote_author"),
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onCopyQuoteClick,
          shape = RoundedCornerShape(24.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
          modifier = Modifier.heightIn(min = 48.dp).testTag("copy_quote_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_copy_quote),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        OutlinedButton(
          onClick = onShareQuoteClick,
          shape = RoundedCornerShape(24.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
          modifier = Modifier.heightIn(min = 48.dp).testTag("share_quote_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Share,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_share_quote),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyCatalogCard() {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("empty_catalog_card"),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Outlined.FormatQuote,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(40.dp),
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.empty_catalog_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.empty_catalog_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun NewQuoteButton(
  enabled: Boolean,
  quoteChangeCount: Int,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.96f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "new_quote_scale",
    )
  val iconRotation by
    animateFloatAsState(
      targetValue = quoteChangeCount * 180f,
      animationSpec = tween(durationMillis = 280),
      label = "new_quote_icon_rotation",
    )

  Button(
    onClick = onClick,
    enabled = enabled,
    interactionSource = interactionSource,
    shape = RoundedCornerShape(28.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
      ),
    elevation =
      ButtonDefaults.buttonElevation(
        defaultElevation = 3.dp,
        pressedElevation = 1.dp,
        disabledElevation = 0.dp,
      ),
    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
    modifier =
      Modifier
        .scale(scale)
        .heightIn(min = 56.dp)
        .widthIn(min = 210.dp)
        .testTag("new_quote_button"),
  ) {
    Icon(
      imageVector = Icons.Rounded.Refresh,
      contentDescription = null,
      modifier = Modifier.size(20.dp).rotate(iconRotation),
    )
    Spacer(modifier = Modifier.width(10.dp))
    Text(
      text = stringResource(R.string.action_new_quote),
      style = MaterialTheme.typography.labelLarge,
    )
  }
}
