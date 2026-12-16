package com.example.data

import com.example.model.Quote

class QuoteDeckEngine(
  private val quotes: List<Quote>,
  private val shuffler: (List<Quote>) -> List<Quote> = { it.shuffled() },
) {
  private var shuffledDeck: List<Quote> = emptyList()
  private var nextIndex: Int = 0
  private var currentQuote: Quote? = null

  val isEmpty: Boolean
    get() = quotes.isEmpty()

  fun initialQuote(): Quote? {
    if (quotes.isEmpty()) return null
    shuffledDeck = shuffler(quotes)
    nextIndex = 0
    return drawNextInternal()
  }

  fun nextQuote(): Quote? {
    if (quotes.isEmpty()) return null
    if (quotes.size == 1) {
      currentQuote = quotes.first()
      return currentQuote
    }
    if (nextIndex >= shuffledDeck.size) {
      val reshuffled = shuffler(quotes).toMutableList()
      val previousId = currentQuote?.id
      if (reshuffled.size > 1 && reshuffled.first().id == previousId) {
        val swap = reshuffled[0]
        reshuffled[0] = reshuffled[1]
        reshuffled[1] = swap
      }
      shuffledDeck = reshuffled
      nextIndex = 0
    }
    return drawNextInternal()
  }

  private fun drawNextInternal(): Quote? {
    if (nextIndex >= shuffledDeck.size) return currentQuote
    val next = shuffledDeck[nextIndex]
    nextIndex += 1
    currentQuote = next
    return next
  }
}
