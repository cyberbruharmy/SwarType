package expo.modules.tinyasr.engine

enum class SpokenCommand {
  NEW_LINE,
  NEW_PARAGRAPH,
  DELETE_THAT
}

/**
 * Recognizes standalone spoken commands and removes the last sentence written by SwarType.
 */
object SpokenCommands {
  private val TRAILING_PUNCTUATION = setOf('.', ',', '!', '?', '।', '॥', ';', ':')
  private val SENTENCE_BOUNDARIES = setOf('.', '!', '?', '।', '॥', '\n')
  private val WHITESPACE_RUN = Regex("\\s+")

  fun matchStandalone(utterance: String): SpokenCommand? {
    var end = utterance.length
    while (end > 0 && (utterance[end - 1].isWhitespace() || utterance[end - 1] in TRAILING_PUNCTUATION)) {
      end--
    }
    val core = utterance.substring(0, end).trim().replace(WHITESPACE_RUN, " ").lowercase()
    return when (core) {
      "new line", "नई लाइन" -> SpokenCommand.NEW_LINE
      "new paragraph", "नया पैराग्राफ" -> SpokenCommand.NEW_PARAGRAPH
      "delete that", "यह हटाओ" -> SpokenCommand.DELETE_THAT
      else -> null
    }
  }

  /**
   * Returns [text] with only its final sentence removed.
   */
  fun removeLastSentence(text: String): String {
    if (text.isEmpty()) return ""
    var i = text.length - 1
    while (i >= 0 && text[i].isWhitespace()) i--
    while (i >= 0 && text[i] in TRAILING_PUNCTUATION) i--
    while (i >= 0) {
      if (text[i] in SENTENCE_BOUNDARIES) {
        return text.substring(0, i + 1)
      }
      i--
    }
    return ""
  }
}
