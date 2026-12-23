package io.github.afrizz19.statusbarlyric.ui

import android.content.Context
import android.content.res.Configuration
import io.github.afrizz19.statusbarlyric.R
import java.util.Locale

/**
 * App UI language. Stored in a private preference file (separate from [io.github.afrizz19.statusbarlyric.prefs.LyricPrefs],
 * which is shared with the SystemUI hook) and applied by wrapping the activity's base context
 * in [MainActivity.attachBaseContext] so every `stringResource` call picks the chosen locale.
 */
object AppLocale {
    const val TAG_SYSTEM = "system"
    const val TAG_ZH_CN = "zh-CN"
    const val TAG_EN = "en"

    private const val PREFS = "app_locale"
    private const val KEY_LANGUAGE = "language"

    /** Options shown in the language picker, in this order. */
    val options: List<Pair<String, Int>> = listOf(
        TAG_SYSTEM to R.string.language_system,
        TAG_ZH_CN to R.string.language_zh,
        TAG_EN to R.string.language_en,
    )

    fun currentTag(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, TAG_SYSTEM) ?: TAG_SYSTEM

    fun setLanguage(context: Context, tag: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, tag)
            .apply()
    }

    /** Returns a context whose resources use the chosen language, or [base] for the system default. */
    fun wrap(base: Context): Context {
        val tag = currentTag(base)
        if (tag == TAG_SYSTEM) return base
        val locale = Locale.forLanguageTag(tag)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}
