package expo.modules.tinyasr.engine

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Stores up to [MAX_ENTRIES] personal dictionary pairs in the app's private storage.
 */
object PersonalDictionaryStore {
  const val MAX_ENTRIES = 500
  private const val FILE_NAME = "personal_dictionary.json"
  private val lock = Any()

  private fun file(context: Context): File =
    File(context.applicationContext.filesDir, FILE_NAME)

  fun load(context: Context): List<DictionaryEntry> = synchronized(lock) {
    val target = file(context)
    if (!target.exists() || target.length() == 0L) return emptyList()
    return try {
      fromJson(target.readText(Charsets.UTF_8))
    } catch (_: Throwable) {
      emptyList()
    }
  }

  fun save(context: Context, entries: List<DictionaryEntry>): List<DictionaryEntry> = synchronized(lock) {
    val sanitized = sanitize(entries)
    val target = file(context)
    val tmp = File(target.parentFile, "$FILE_NAME.tmp")
    tmp.writeText(toJson(sanitized), Charsets.UTF_8)
    if (target.exists()) target.delete()
    if (!tmp.renameTo(target)) {
      target.writeText(toJson(sanitized), Charsets.UTF_8)
      tmp.delete()
    }
    sanitized
  }

  fun sanitize(entries: List<DictionaryEntry>): List<DictionaryEntry> {
    val seen = HashSet<String>()
    val out = ArrayList<DictionaryEntry>(minOf(entries.size, MAX_ENTRIES))
    for (entry in entries) {
      val heard = entry.heardAs.trim()
      val write = entry.writeAs.trim()
      if (heard.isEmpty() || write.isEmpty()) continue
      val key = heard.lowercase()
      if (seen.add(key)) {
        out.add(DictionaryEntry(heard, write))
        if (out.size >= MAX_ENTRIES) break
      }
    }
    return out
  }

  fun toJson(entries: List<DictionaryEntry>): String {
    val arr = JSONArray()
    for (entry in entries) {
      arr.put(
        JSONObject().apply {
          put("heardAs", entry.heardAs)
          put("writeAs", entry.writeAs)
        }
      )
    }
    return arr.toString(2)
  }

  fun fromJson(raw: String): List<DictionaryEntry> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return emptyList()
    val arr = when {
      trimmed.startsWith("[") -> JSONArray(trimmed)
      trimmed.startsWith("{") -> JSONObject(trimmed).getJSONArray("entries")
      else -> throw IllegalArgumentException("Expected a JSON array of dictionary entries.")
    }
    val out = ArrayList<DictionaryEntry>(arr.length())
    for (i in 0 until arr.length()) {
      val obj = arr.optJSONObject(i) ?: continue
      val heard = obj.optString("heardAs", "").trim()
      val write = obj.optString("writeAs", "").trim()
      if (heard.isNotEmpty() && write.isNotEmpty()) {
        out.add(DictionaryEntry(heard, write))
      }
    }
    return sanitize(out)
  }
}
