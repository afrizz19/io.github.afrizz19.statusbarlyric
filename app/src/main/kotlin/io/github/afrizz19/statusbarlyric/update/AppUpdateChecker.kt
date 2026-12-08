package io.github.afrizz19.statusbarlyric.update

import android.util.Log
import io.github.afrizz19.statusbarlyric.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val version: String,
    val downloadUrl: String,
    val releasePageUrl: String,
)

sealed interface UpdateOutcome {
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateOutcome
    data class UpToDate(val latestVersion: String) : UpdateOutcome
    data object NoReleases : UpdateOutcome
    data class Failed(val reason: String) : UpdateOutcome
}

/**
 * Checks GitHub Releases for a newer version of this module. Call off the main thread.
 */
object AppUpdateChecker {
    private const val TAG = "AppUpdateChecker"
    const val RELEASES_PAGE_URL =
        "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases"
    private const val DEFAULT_LATEST_RELEASE_URL =
        "https://api.github.com/repos/afrizz19/io.github.afrizz19.statusbarlyric/releases/latest"

    fun checkForUpdate(
        currentVersion: String = BuildConfig.VERSION_NAME,
        latestReleaseUrl: String = DEFAULT_LATEST_RELEASE_URL,
    ): UpdateOutcome {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(latestReleaseUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "StatusBarLyric16/${BuildConfig.VERSION_NAME}")
            }

            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) return UpdateOutcome.NoReleases
            if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) {
                return UpdateOutcome.Failed("GitHub API rate limit reached (HTTP $code)")
            }
            if (code != HttpURLConnection.HTTP_OK) {
                return UpdateOutcome.Failed("Server returned HTTP $code")
            }

            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use(BufferedReader::readText)
            evaluateRelease(body, currentVersion)
        } catch (t: Throwable) {
            Log.w(TAG, "update check failed", t)
            UpdateOutcome.Failed(t.message?.takeIf { it.isNotBlank() } ?: "Network request failed")
        } finally {
            conn?.disconnect()
        }
    }

    internal fun evaluateRelease(body: String, currentVersion: String): UpdateOutcome {
        val root = try {
            JSONObject(body)
        } catch (_: Throwable) {
            return UpdateOutcome.Failed("Invalid JSON response from GitHub")
        }

        if (root.optBoolean("draft", false)) return UpdateOutcome.NoReleases

        val rawTag = root.optString("tag_name", "").trim()
        val normalizedLatest = normalizeVersion(rawTag)
        if (normalizedLatest.isEmpty()) {
            return UpdateOutcome.Failed("Release tag missing in GitHub response")
        }

        val releasePageUrl = root.optString("html_url", "")
            .takeIf { it.startsWith("https://") }
            ?: RELEASES_PAGE_URL
        val apkUrl = selectApkUrl(root.optJSONArray("assets")) ?: releasePageUrl

        return if (compareVersions(normalizedLatest, currentVersion) > 0) {
            UpdateOutcome.UpdateAvailable(
                ReleaseInfo(
                    version = normalizedLatest,
                    downloadUrl = apkUrl,
                    releasePageUrl = releasePageUrl,
                ),
            )
        } else {
            UpdateOutcome.UpToDate(normalizedLatest)
        }
    }

    internal fun compareVersions(candidate: String, current: String): Int {
        val (candCore, candPre) = splitVersion(candidate)
        val (currCore, currPre) = splitVersion(current)
        val maxLen = maxOf(candCore.size, currCore.size)
        for (i in 0 until maxLen) {
            val a = candCore.getOrElse(i) { 0 }
            val b = currCore.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        // Stable releases sort ahead of pre-releases sharing the same numeric core.
        if (candPre == null && currPre != null) return 1
        if (candPre != null && currPre == null) return -1
        if (candPre != null && currPre != null) return candPre.compareTo(currPre)
        return 0
    }

    internal fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V")

    private fun splitVersion(raw: String): Pair<List<Int>, String?> {
        val clean = normalizeVersion(raw).substringBefore('+')
        val dashIdx = clean.indexOf('-')
        val coreText = if (dashIdx >= 0) clean.substring(0, dashIdx) else clean
        val pre = if (dashIdx >= 0) clean.substring(dashIdx + 1).takeIf { it.isNotEmpty() } else null
        val nums = coreText.split('.').map { it.toIntOrNull() ?: 0 }
        return nums to pre
    }

    private fun selectApkUrl(assets: JSONArray?): String? {
        if (assets == null) return null
        var fallbackApk: String? = null
        for (i in 0 until assets.length()) {
            val item = assets.optJSONObject(i) ?: continue
            val name = item.optString("name", "")
            val url = item.optString("browser_download_url", "")
            if (!url.startsWith("https://") || !name.endsWith(".apk", ignoreCase = true)) continue
            if (name.contains("release", ignoreCase = true)) return url
            if (fallbackApk == null) fallbackApk = url
        }
        return fallbackApk
    }
}
