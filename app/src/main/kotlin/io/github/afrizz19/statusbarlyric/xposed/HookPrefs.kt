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
    private const val RETRY_CONSTRUCT_MS = 5000L

    private var prefs: XSharedPreferences? = null
    private var lastReload = 0L
    private var lastConstruct = 0L
    private var accessible = false
    private var warned = false
    private var loggedLoaded = false

    private fun current(nowMs: Long): XSharedPreferences? {
        var existing = prefs
        if (existing == null ||
            (!accessible && nowMs - lastConstruct >= RETRY_CONSTRUCT_MS)
        ) {
            lastConstruct = nowMs
            existing = runCatching {
                XSharedPreferences(BuildConfig.APPLICATION_ID, LyricPrefs.FILE)
            }.getOrNull()?.also {
                prefs = it
                lastReload = 0L
                accessible = false
            }
        }

        if (existing == null) return null

        // Reload before checking accessibility: Xposed bridges (such as Vector / RemotePreferences)
        // may populate entries via FD/Binder even when File.canRead() returns false under SELinux.
        val reloaded = if (nowMs - lastReload >= RELOAD_MS) {
            lastReload = nowMs
            runCatching { existing.reload() }
            true
        } else {
            false
        }

        if (!accessible || reloaded) {
            val fileReadable = runCatching { existing.file?.canRead() == true }.getOrDefault(false)
            val hasEntries = if (fileReadable) {
                true
            } else {
                runCatching { existing.all.isNotEmpty() }.getOrElse {
                    runCatching { existing.contains(LyricPrefs.KEY_TEXT_COLOR) }.getOrDefault(false)
                }
            }
            accessible = fileReadable || hasEntries

            if (!accessible) {
                if (!warned) {
                    warned = true
                    XposedBridge.log(
                        "$TAG: settings not readable (${existing.file}); using defaults. " +
                            "Open the app once with the module enabled."
                    )
                }
                return null
            }

            if (!loggedLoaded) {
                loggedLoaded = true
                XposedBridge.log(
                    "$TAG: settings loaded (fileReadable=$fileReadable, entries=${runCatching { existing.all.size }.getOrDefault(0)})"
                )
            }
        }

        return existing
    }

    /** Everything that affects painting, or defaults if the file isn't readable yet. */
    fun style(nowMs: Long): LyricPrefs.Style {
        val prefs = current(nowMs) ?: return LyricPrefs.Style.DEFAULT
        return LyricPrefs.style(prefs)
    }
}
