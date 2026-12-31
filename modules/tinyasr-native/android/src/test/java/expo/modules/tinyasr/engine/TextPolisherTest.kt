package expo.modules.tinyasr.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class TextPolisherTest {
  @Test
  fun emptyDictionaryReturnsInputUnchanged() {
    val input = "Hello zee scaler, how are you?"
    assertEquals(input, TextPolisher.polish(input, emptyList()))
    assertEquals("", TextPolisher.polish("", listOf(DictionaryEntry("hello", "hi"))))
  }

  @Test
  fun replacesWholeWordsCaseInsensitivelyAndKeepsPunctuation() {
    val entries = listOf(DictionaryEntry("zee scaler", "Zscaler"))
    assertEquals(
      "Open Zscaler, then check Zscaler's logs.",
      TextPolisher.polish("Open Zee Scaler, then check zee scaler's logs.", entries)
    )
    // Must not match inside another word
    assertEquals(
      "breeze scalers",
      TextPolisher.polish("breeze scalers", entries)
    )
  }

  @Test
  fun longestPhraseWinsWhenOverlapping() {
    val entries = listOf(
      DictionaryEntry("new", "old"),
      DictionaryEntry("new delhi", "New Delhi"),
      DictionaryEntry("new delhi airport", "IGI Airport")
    )
    assertEquals(
      "Landed at IGI Airport near New Delhi.",
      TextPolisher.polish("Landed at new delhi airport near new delhi.", entries)
    )
  }

  @Test
  fun singlePassPreventsChaining() {
    val entries = listOf(
      DictionaryEntry("alpha", "beta"),
      DictionaryEntry("beta", "gamma")
    )
    assertEquals("beta and gamma", TextPolisher.polish("alpha and beta", entries))
  }

  @Test
  fun worksWithDevanagariAndCombiningMarks() {
    val entries = listOf(
      DictionaryEntry("ज़ी स्केलर", "Zscaler"),
      DictionaryEntry("सवर टाइप", "SwarType")
    )
    assertEquals(
      "मैंने Zscaler और SwarType इस्तेमाल किया।",
      TextPolisher.polish("मैंने ज़ी स्केलर और सवर टाइप इस्तेमाल किया।", entries)
    )
    // Must not match when followed immediately by another Devanagari letter
    assertEquals(
      "सवर टाइपवाला",
      TextPolisher.polish("सवर टाइपवाला", entries)
    )
  }

  @Test
  fun handles500EntriesCorrectlyAndQuickly() {
    val entries = (1..500).map { i ->
      DictionaryEntry("term$i", "Replacement$i")
    }
    val input = "Testing term1, term250, and term500."
    assertEquals("Testing Replacement1, Replacement250, and Replacement500.", TextPolisher.polish(input, entries))
  }
}
