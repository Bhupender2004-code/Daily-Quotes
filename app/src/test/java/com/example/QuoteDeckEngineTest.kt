package com.example

import com.example.data.QuoteCatalog
import com.example.data.QuoteDeckEngine
import com.example.model.Quote
import com.example.util.QuoteSharing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuoteDeckEngineTest {

  @Test
  fun catalog_containsAtLeastThirtyUniqueVerifiedQuotes() {
    val quotes = QuoteCatalog.quotes
    assertTrue("Expected at least 30 quotes", quotes.size >= 30)
    assertEquals("Expected unique IDs", quotes.size, quotes.map { it.id }.distinct().size)
    assertTrue(
      "Expected non-blank text and author for all quotes",
      quotes.all { it.text.isNotBlank() && it.author.isNotBlank() },
    )
  }

  @Test
  fun emptyCatalog_returnsNullSafely() {
    val engine = QuoteDeckEngine(emptyList())
    assertTrue(engine.isEmpty)
    assertNull(engine.initialQuote())
    assertNull(engine.nextQuote())
  }

  @Test
  fun fullCycle_doesNotRepeatUntilExhausted_andAvoidsBoundaryDuplicate() {
    val quotes = QuoteCatalog.quotes
    // Deterministic shuffler that always returns the exact input order,
    // which would repeat the last quote at boundary without boundary protection.
    val engine = QuoteDeckEngine(quotes = quotes, shuffler = { it })

    val seenFirstCycle = mutableListOf<Int>()
    val first = engine.initialQuote()
    assertNotNull(first)
    seenFirstCycle.add(first!!.id)

    repeat(quotes.size - 1) {
      val next = engine.nextQuote()
      assertNotNull(next)
      assertNotEquals(seenFirstCycle.last(), next!!.id)
      seenFirstCycle.add(next.id)
    }

    assertEquals(quotes.size, seenFirstCycle.distinct().size)

    // Drawing across the reshuffle boundary must not repeat the last quote from cycle 1
    val firstOfSecondCycle = engine.nextQuote()
    assertNotNull(firstOfSecondCycle)
    assertNotEquals(seenFirstCycle.last(), firstOfSecondCycle!!.id)
  }

  @Test
  fun formatQuote_includesTextAndAuthor() {
    val quote = Quote(id = 99, text = "Stay curious.", author = "Test Author")
    assertEquals("\"Stay curious.\" — Test Author", QuoteSharing.formatQuote(quote))
  }
}
