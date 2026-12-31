package expo.modules.tinyasr.engine

data class DictionaryEntry(
  val heardAs: String,
  val writeAs: String
)

/**
 * Applies personal dictionary replacements in a single left-to-right pass.
 *
 * - Whole words only (Unicode letter, digit, and combining mark boundaries for Devanagari/Latin).
 * - Case-insensitive matching.
 * - Longest "heard as" phrase wins when phrases overlap.
 * - Single pass so replacement text never triggers another replacement.
 * - Preserves all surrounding punctuation and whitespace.
 */
object TextPolisher {
  fun polish(text: String, entries: List<DictionaryEntry>): String {
    if (text.isEmpty() || entries.isEmpty()) return text

    val normalized = entries
      .mapNotNull { entry ->
        val heard = entry.heardAs.trim()
        if (heard.isEmpty()) null else DictionaryEntry(heard, entry.writeAs)
      }
      .sortedByDescending { it.heardAs.length }
      .distinctBy { it.heardAs.lowercase() }

    if (normalized.isEmpty()) return text

    val byFirstChar = HashMap<Char, MutableList<DictionaryEntry>>()
    for (entry in normalized) {
      val key = entry.heardAs[0].lowercaseChar()
      byFirstChar.getOrPut(key) { mutableListOf() }.add(entry)
    }

    val sb = StringBuilder(text.length)
    var i = 0
    val len = text.length
    while (i < len) {
      val atWordStart = i == 0 || !isWordChar(text[i - 1])
      if (atWordStart) {
        val candidates = byFirstChar[text[i].lowercaseChar()]
        if (candidates != null) {
          var matched: DictionaryEntry? = null
          for (entry in candidates) {
            val target = entry.heardAs
            val end = i + target.length
            if (end <= len &&
              text.regionMatches(i, target, 0, target.length, ignoreCase = true) &&
              (end == len || !isWordChar(text[end]))
            ) {
              matched = entry
              break
            }
          }
          if (matched != null) {
            sb.append(matched.writeAs)
            i += matched.heardAs.length
            continue
          }
        }
      }
      sb.append(text[i])
      i++
    }
    return sb.toString()
  }

  private fun isWordChar(ch: Char): Boolean {
    if (ch.isLetterOrDigit()) return true
    val type = Character.getType(ch)
    return type == Character.NON_SPACING_MARK.toInt() ||
      type == Character.COMBINING_SPACING_MARK.toInt() ||
      type == Character.ENCLOSING_MARK.toInt()
  }
}
