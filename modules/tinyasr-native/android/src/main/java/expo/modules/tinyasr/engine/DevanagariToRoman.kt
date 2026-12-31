package expo.modules.tinyasr.engine

/**
 * Rule-based Devanagari-to-Roman (Hinglish) transliterator with a common-word list
 * and silent-'a' (schwa) deletion. English words, numbers, and punctuation pass through unchanged.
 */
object DevanagariToRoman {
  private val COMMON_WORDS: Map<String, String> = mapOf(
    "है" to "hai",
    "हैं" to "hain",
    "नहीं" to "nahi",
    "नही" to "nahi",
    "मैं" to "main",
    "क्या" to "kya",
    "में" to "mein",
    "हूँ" to "hoon",
    "हूं" to "hoon",
    "को" to "ko",
    "की" to "ki",
    "का" to "ka",
    "के" to "ke",
    "से" to "se",
    "ने" to "ne",
    "पर" to "par",
    "और" to "aur",
    "या" to "ya",
    "तो" to "to",
    "भी" to "bhi",
    "ही" to "hi",
    "यह" to "yeh",
    "ये" to "ye",
    "वह" to "woh",
    "वो" to "wo",
    "हम" to "hum",
    "तुम" to "tum",
    "आप" to "aap",
    "था" to "tha",
    "थी" to "thi",
    "थे" to "the",
    "थीं" to "theen",
    "हो" to "ho",
    "हों" to "hon",
    "कर" to "kar",
    "किया" to "kiya",
    "किए" to "kiye",
    "गया" to "gaya",
    "गई" to "gayi",
    "गए" to "gaye",
    "रहा" to "raha",
    "रही" to "rahi",
    "रहे" to "rahe",
    "बहुत" to "bahut",
    "अभी" to "abhi",
    "कल" to "kal",
    "आज" to "aaj",
    "कब" to "kab",
    "कहाँ" to "kahan",
    "कहां" to "kahan",
    "क्यों" to "kyon",
    "कैसे" to "kaise",
    "कैसा" to "kaisa",
    "कैसी" to "kaisi",
    "कौन" to "kaun",
    "कुछ" to "kuch",
    "सब" to "sab",
    "जब" to "jab",
    "तब" to "tab",
    "अगर" to "agar",
    "लेकिन" to "lekin",
    "क्योंकि" to "kyunki",
    "इसलिए" to "isliye",
    "ठीक" to "theek",
    "अच्छा" to "achha",
    "कृपया" to "kripya",
    "धन्यवाद" to "dhanyavaad",
    "नमस्ते" to "namaste",
    "मुझे" to "mujhe",
    "मेरा" to "mera",
    "मेरी" to "meri",
    "मेरे" to "mere",
    "तुम्हारा" to "tumhara",
    "आपका" to "aapka",
    "आपकी" to "aapki",
    "आपके" to "aapke",
    "उनका" to "unka",
    "उसका" to "uska",
    "इस" to "is",
    "उस" to "us",
    "इन" to "in",
    "उन" to "un",
    "एक" to "ek",
    "दो" to "do",
    "तीन" to "teen",
    "चार" to "chaar",
    "पांच" to "paanch",
    "पाँच" to "paanch",
    "छह" to "chhah",
    "सात" to "saat",
    "आठ" to "aath",
    "नौ" to "nau",
    "दस" to "das",
    "हाँ" to "haan",
    "हां" to "haan",
    "जी" to "ji",
    "वहाँ" to "wahan",
    "वहां" to "wahan",
    "यहाँ" to "yahan",
    "यहां" to "yahan",
    "जहाँ" to "jahan",
    "जहां" to "jahan",
    "साथ" to "saath",
    "पास" to "paas",
    "बाद" to "baad",
    "पहले" to "pehle",
    "लिए" to "liye",
    "वाला" to "wala",
    "वाली" to "wali",
    "वाले" to "wale",
    "होगा" to "hoga",
    "होगी" to "hogi",
    "होंगे" to "honge",
    "सकता" to "sakta",
    "सकती" to "sakti",
    "सकते" to "sakte",
    "चाहिए" to "chahiye",
    "पता" to "pata",
    "काम" to "kaam",
    "नाम" to "naam",
    "घर" to "ghar",
    "दिन" to "din",
    "रात" to "raat",
    "समय" to "samay",
    "बात" to "baat",
    "लोग" to "log",
    "सही" to "sahi",
    "गलत" to "galat",
    "नया" to "naya",
    "नयी" to "nayi",
    "नई" to "nayi",
    "नए" to "naye",
    "पुराना" to "purana",
    "बड़ा" to "bada",
    "छोटा" to "chhota",
    "जाना" to "jaana",
    "आना" to "aana",
    "खाना" to "khaana",
    "पीना" to "peena",
    "देना" to "dena",
    "लेना" to "lena",
    "बोलना" to "bolna",
    "सुनना" to "sunna",
    "देखना" to "dekhna",
    "मिलना" to "milna",
    "चलना" to "chalna",
    "रुकना" to "rukna",
    "ज़्यादा" to "zyaada",
    "ताज़ा" to "taaza"
  )

  private val INDEPENDENT_VOWELS: Map<Char, String> = mapOf(
    'अ' to "a", 'आ' to "aa", 'इ' to "i", 'ई' to "ee",
    'उ' to "u", 'ऊ' to "oo", 'ऋ' to "ri", 'ए' to "e",
    'ऐ' to "ai", 'ओ' to "o", 'औ' to "au", 'ऑ' to "o", 'ऍ' to "e"
  )

  private val MATRAS: Map<Char, String> = mapOf(
    'ा' to "aa", 'ि' to "i", 'ी' to "ee", 'ु' to "u",
    'ू' to "oo", 'ृ' to "ri", 'े' to "e", 'ै' to "ai",
    'ो' to "o", 'ौ' to "au", 'ॉ' to "o", 'ॅ' to "e"
  )

  private val CONSONANTS: Map<Char, String> = mapOf(
    'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "ng",
    'च' to "ch", 'छ' to "chh", 'ज' to "j", 'झ' to "jh", 'ञ' to "ny",
    'ट' to "t", 'ठ' to "th", 'ड' to "d", 'ढ' to "dh", 'ण' to "n",
    'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
    'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
    'य' to "y", 'र' to "r", 'ल' to "l", 'व' to "v",
    'श' to "sh", 'ष' to "sh", 'स' to "s", 'ह' to "h", 'ळ' to "l"
  )

  private val NUKTA_CONSONANTS: Map<Char, String> = mapOf(
    'क' to "q", 'ख' to "kh", 'ग' to "gh", 'ज' to "z",
    'ड' to "d", 'ढ' to "dh", 'फ' to "f", 'य' to "y"
  )

  private val PRECOMPOSED_NUKTA: Map<Char, String> = mapOf(
    'क़' to "q", 'ख़' to "kh", 'ग़' to "gh", 'ज़' to "z",
    'ड़' to "d", 'ढ़' to "dh", 'फ़' to "f", 'य़' to "y"
  )

  private enum class VowelKind { NONE, IMPLICIT_A, EXPLICIT }

  private data class Unit(
    val base: String,
    val isConsonant: Boolean,
    var vowelKind: VowelKind,
    var vowelText: String,
    var nasal: Char? = null,
    var visarga: Boolean = false
  )

  fun convert(text: String): String {
    if (text.isEmpty()) return text
    val out = StringBuilder(text.length)
    var i = 0
    while (i < text.length) {
      val ch = text[i]
      when {
        ch == '।' || ch == '॥' -> {
          out.append('.')
          i++
        }
        ch in '०'..'९' -> {
          out.append(('0'.code + (ch.code - '०'.code)).toChar())
          i++
        }
        isDevanagariWordChar(ch) -> {
          val start = i
          while (i < text.length && isDevanagariWordChar(text[i])) i++
          val word = text.substring(start, i)
          out.append(convertWord(word))
        }
        else -> {
          out.append(ch)
          i++
        }
      }
    }
    return out.toString()
  }

  private fun isDevanagariWordChar(ch: Char): Boolean {
    if (ch == '।' || ch == '॥' || ch in '०'..'९') return false
    return ch in '\u0900'..'\u097F'
  }

  private fun convertWord(word: String): String {
    COMMON_WORDS[word]?.let { return it }

    val units = ArrayList<Unit>(word.length)
    var i = 0
    while (i < word.length) {
      val ch = word[i]
      val indVowel = INDEPENDENT_VOWELS[ch]
      if (indVowel != null) {
        val unit = Unit(indVowel, isConsonant = false, vowelKind = VowelKind.EXPLICIT, vowelText = "")
        i++
        i = consumeModifiers(word, i, unit)
        units.add(unit)
        continue
      }

      // Check special conjuncts: क्ष, त्र, ज्ञ, श्र
      if (i + 2 < word.length && word[i + 1] == '्') {
        val conjunct = when {
          ch == 'क' && word[i + 2] == 'ष' -> "ksh"
          ch == 'त' && word[i + 2] == 'र' -> "tr"
          ch == 'ज' && word[i + 2] == 'ञ' -> "gy"
          ch == 'श' && word[i + 2] == 'र' -> "shr"
          else -> null
        }
        if (conjunct != null) {
          i += 3
          val unit = Unit(conjunct, isConsonant = true, vowelKind = VowelKind.IMPLICIT_A, vowelText = "a")
          i = consumeVowelAndModifiers(word, i, unit)
          units.add(unit)
          continue
        }
      }

      val preNukta = PRECOMPOSED_NUKTA[ch]
      if (preNukta != null) {
        i++
        val unit = Unit(preNukta, isConsonant = true, vowelKind = VowelKind.IMPLICIT_A, vowelText = "a")
        i = consumeVowelAndModifiers(word, i, unit)
        units.add(unit)
        continue
      }

      val cons = CONSONANTS[ch]
      if (cons != null) {
        i++
        var base = cons
        if (i < word.length && word[i] == '़') {
          base = NUKTA_CONSONANTS[ch] ?: cons
          i++
        }
        val unit = Unit(base, isConsonant = true, vowelKind = VowelKind.IMPLICIT_A, vowelText = "a")
        i = consumeVowelAndModifiers(word, i, unit)
        units.add(unit)
        continue
      }

      // Unhandled Devanagari mark/symbol: skip safely
      i++
    }

    if (units.isEmpty()) return ""

    // Silent 'a' (schwa deletion) and natural Hinglish word-final 'ा' -> 'a':
    // 1. Word-final consonant drops implicit 'a', and word-final 'ा' becomes 'a' (e.g. karna, ladka).
    val last = units.last()
    if (last.isConsonant && last.vowelKind == VowelKind.IMPLICIT_A) {
      last.vowelKind = VowelKind.NONE
      last.vowelText = ""
    } else if (last.isConsonant && last.vowelText == "aa" && last.nasal == null && !last.visarga) {
      last.vowelText = "a"
    }

    // 2. Medial open-syllable schwa deletion: C1(V) + C2(implicit a) + C3(explicit vowel) -> drop C2's 'a'.
    for (idx in 1 until units.size - 1) {
      val prev = units[idx - 1]
      val curr = units[idx]
      val next = units[idx + 1]
      if (curr.isConsonant &&
        curr.vowelKind == VowelKind.IMPLICIT_A &&
        curr.nasal == null &&
        prev.vowelKind != VowelKind.NONE &&
        next.isConsonant &&
        next.vowelKind == VowelKind.EXPLICIT
      ) {
        curr.vowelKind = VowelKind.NONE
        curr.vowelText = ""
      }
    }

    val sb = StringBuilder(units.size * 2)
    for (idx in units.indices) {
      val u = units[idx]
      sb.append(u.base)
      sb.append(u.vowelText)
      when (u.nasal) {
        'ं' -> {
          val nextBase = units.getOrNull(idx + 1)?.base
          val labial = nextBase != null && (nextBase.startsWith("p") || nextBase.startsWith("b") || nextBase.startsWith("m"))
          sb.append(if (labial) 'm' else 'n')
        }
        'ँ' -> sb.append('n')
      }
      if (u.visarga) sb.append('h')
    }
    return sb.toString()
  }

  private fun consumeVowelAndModifiers(word: String, start: Int, unit: Unit): Int {
    var i = start
    if (i < word.length) {
      val next = word[i]
      if (next == '्') {
        unit.vowelKind = VowelKind.NONE
        unit.vowelText = ""
        i++
        return i
      }
      val matra = MATRAS[next]
      if (matra != null) {
        unit.vowelKind = VowelKind.EXPLICIT
        unit.vowelText = matra
        i++
      }
    }
    return consumeModifiers(word, i, unit)
  }

  private fun consumeModifiers(word: String, start: Int, unit: Unit): Int {
    var i = start
    while (i < word.length) {
      when (word[i]) {
        'ं', 'ँ' -> {
          unit.nasal = word[i]
          i++
        }
        'ः' -> {
          unit.visarga = true
          i++
        }
        else -> break
      }
    }
    return i
  }
}
