package expo.modules.tinyasr.ime

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import expo.modules.tinyasr.engine.DictationSettings

/** Colors for the voice keyboard. Mirrors `src/theme/palette.ts` in the companion app. */
internal data class KeyboardTheme(
  val isDark: Boolean,
  val background: Int,
  val key: Int,
  val keyQuiet: Int,
  val text: Int,
  val textMuted: Int,
  val accent: Int,
  val onAccent: Int,
  val danger: Int,
  val ripple: Int
) {
  companion object {
    private val LIGHT = KeyboardTheme(
      isDark = false,
      background = Color.parseColor("#ECEBE3"),
      key = Color.parseColor("#FFFFFF"),
      keyQuiet = Color.parseColor("#DCDBD0"),
      text = Color.parseColor("#12201D"),
      textMuted = Color.parseColor("#566560"),
      accent = Color.parseColor("#0B5A4E"),
      onAccent = Color.parseColor("#FFFFFF"),
      danger = Color.parseColor("#C62F2F"),
      ripple = Color.parseColor("#1F12201D")
    )

    private val DARK = KeyboardTheme(
      isDark = true,
      background = Color.parseColor("#101715"),
      key = Color.parseColor("#24312D"),
      keyQuiet = Color.parseColor("#1A2421"),
      text = Color.parseColor("#F3F4EE"),
      textMuted = Color.parseColor("#9BABA5"),
      accent = Color.parseColor("#FFB733"),
      onAccent = Color.parseColor("#1F1500"),
      danger = Color.parseColor("#FF9A93"),
      ripple = Color.parseColor("#2EF3F4EE")
    )

    fun resolve(context: Context): KeyboardTheme {
      val isDark = when (DictationSettings.load(context).themeMode) {
        "light" -> false
        "dark" -> true
        else -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
          Configuration.UI_MODE_NIGHT_YES
      }
      return if (isDark) DARK else LIGHT
    }
  }
}
