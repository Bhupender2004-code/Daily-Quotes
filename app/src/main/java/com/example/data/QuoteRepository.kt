package com.example.data

import com.example.data.local.FavouriteQuoteDao
import com.example.data.local.FavouriteQuoteEntity
import com.example.model.Quote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuoteRepository(
  private val favouriteQuoteDao: FavouriteQuoteDao,
  quotes: List<Quote> = QuoteCatalog.quotes,
  shuffler: (List<Quote>) -> List<Quote> = { it.shuffled() },
) {
  private val deckEngine = QuoteDeckEngine(quotes = quotes, shuffler = shuffler)

  val isCatalogEmpty: Boolean
    get() = deckEngine.isEmpty

  val favouriteQuotes: Flow<List<Quote>> =
    favouriteQuoteDao.observeAllFavourites().map { entities ->
      entities.map { entity -> Quote(id = entity.id, text = entity.text, author = entity.author) }
    }

  val favouriteIds: Flow<Set<Int>> =
    favouriteQuoteDao.observeFavouriteIds().map { ids -> ids.toSet() }

  fun drawInitialQuote(): Quote? = deckEngine.initialQuote()

  fun drawNextQuote(): Quote? = deckEngine.nextQuote()

  suspend fun toggleFavourite(quote: Quote): Boolean {
    val currentlySaved = favouriteQuoteDao.isFavourite(quote.id)
    return if (currentlySaved) {
      favouriteQuoteDao.deleteById(quote.id)
      false
    } else {
      favouriteQuoteDao.insertFavourite(
        FavouriteQuoteEntity(
          id = quote.id,
          text = quote.text,
          author = quote.author,
          savedAt = System.currentTimeMillis(),
        )
      )
      true
    }
  }

  suspend fun removeFavourite(quoteId: Int) {
    favouriteQuoteDao.deleteById(quoteId)
  }
}
