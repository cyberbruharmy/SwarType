package expo.modules.tinyasr.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpokenCommandsTest {
  @Test
  fun matchesEnglishAndHindiStandaloneCommands() {
    assertEquals(SpokenCommand.NEW_LINE, SpokenCommands.matchStandalone("new line"))
    assertEquals(SpokenCommand.NEW_LINE, SpokenCommands.matchStandalone("New line."))
    assertEquals(SpokenCommand.NEW_LINE, SpokenCommands.matchStandalone("  नई लाइन। "))

    assertEquals(SpokenCommand.NEW_PARAGRAPH, SpokenCommands.matchStandalone("New paragraph!"))
    assertEquals(SpokenCommand.NEW_PARAGRAPH, SpokenCommands.matchStandalone("नया पैराग्राफ"))

    assertEquals(SpokenCommand.DELETE_THAT, SpokenCommands.matchStandalone("Delete that."))
    assertEquals(SpokenCommand.DELETE_THAT, SpokenCommands.matchStandalone("यह हटाओ।"))
  }

  @Test
  fun ignoresCommandsEmbeddedInNormalSentences() {
    assertNull(SpokenCommands.matchStandalone("Add a new line item."))
    assertNull(SpokenCommands.matchStandalone("Please start a new paragraph here"))
    assertNull(SpokenCommands.matchStandalone("Don't delete that file"))
    assertNull(SpokenCommands.matchStandalone("send message"))
    assertNull(SpokenCommands.matchStandalone(""))
  }

  @Test
  fun removesOnlyLastSentence() {
    assertEquals("First sentence.", SpokenCommands.removeLastSentence("First sentence. Second sentence."))
    assertEquals("First sentence.\n", SpokenCommands.removeLastSentence("First sentence.\nSecond sentence."))
    assertEquals("पहला वाक्य।", SpokenCommands.removeLastSentence("पहला वाक्य। दूसरा वाक्य।"))
    assertEquals("", SpokenCommands.removeLastSentence("Only one sentence."))
    assertEquals("", SpokenCommands.removeLastSentence(" Leading space sentence"))
    assertEquals("", SpokenCommands.removeLastSentence(""))
  }
}
