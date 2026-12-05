package io.github.afrizz19.statusbarlyric.xposed

import io.github.afrizz19.statusbarlyric.BuildConfig
import io.github.afrizz19.statusbarlyric.prefs.LyricPrefs
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge

/**
 * Reads the config app's settings from inside SystemUI.
 *
 * The file is only re-read when it has actually changed, and at most every
 * [RELOAD_MS], so this is cheap enough to poll from the render tick — which is what
 * makes colour changes apply live, without restarting SystemUI.
 */
object HookPrefs {

    private const val TAG = "StatusBarLyric16"
    private const val RELOAD_MS = 1000L

    private var prefs: XSharedPreferences? = null
    private var lastReload = 0L
    private var warned = false

    private fun current(nowMs: Long): XSharedPreferences? {
        val existing = prefs ?: runCatching {
            XSharedPreferences(BuildConfig.APPLICATION_ID, LyricPrefs.FILE)
        }.getOrNull()?.also { prefs = it }

        if (existing == null) return null

        if (!existing.file.canRead()) {
            if (!warned) {
                warned = true
                XposedBridge.log(
                    "$TAG: settings not readable (${existing.file}); using defaults. " +
                        "Open the app once with the module enabled."
                )
            }
            return null
        }

        if (nowMs - lastReload >= RELOAD_MS) {
            lastReload = nowMs
            runCatching { existing.reload() }
        }
        return existing
    }

    /** Everything that affects painting, or defaults if the file isn't readable yet. */
    fun style(nowMs: Long): LyricPrefs.Style {
        val prefs = current(nowMs) ?: return LyricPrefs.Style.DEFAULT
        return LyricPrefs.style(prefs)
    }
}
