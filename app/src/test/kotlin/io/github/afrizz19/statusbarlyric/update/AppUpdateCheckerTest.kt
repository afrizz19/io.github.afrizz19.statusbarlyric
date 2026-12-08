package io.github.afrizz19.statusbarlyric.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    @Test
    fun `newer tag prefers release APK asset url`() {
        val json = """
            {
              "tag_name": "v1.2.0",
              "html_url": "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/tag/v1.2.0",
              "draft": false,
              "assets": [
                {
                  "name": "StatusBarLyric16-1.2.0(3)-debug.apk",
                  "browser_download_url": "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/download/v1.2.0/StatusBarLyric16-1.2.0-debug.apk"
                },
                {
                  "name": "StatusBarLyric16-1.2.0(3)-release.apk",
                  "browser_download_url": "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/download/v1.2.0/StatusBarLyric16-1.2.0-release.apk"
                }
              ]
            }
        """.trimIndent()

        val outcome = AppUpdateChecker.evaluateRelease(json, currentVersion = "1.1.0")
        assertTrue(outcome is UpdateOutcome.UpdateAvailable)
        val release = (outcome as UpdateOutcome.UpdateAvailable).release
        assertEquals("1.2.0", release.version)
        assertEquals(
            "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/download/v1.2.0/StatusBarLyric16-1.2.0-release.apk",
            release.downloadUrl,
        )
        assertEquals(
            "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/tag/v1.2.0",
            release.releasePageUrl,
        )
    }

    @Test
    fun `matching version reports up to date`() {
        val json = """
            {
              "tag_name": "v1.1.0",
              "html_url": "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/tag/v1.1.0",
              "assets": []
            }
        """.trimIndent()

        val outcome = AppUpdateChecker.evaluateRelease(json, currentVersion = "1.1.0")
        assertEquals(UpdateOutcome.UpToDate("1.1.0"), outcome)
    }

    @Test
    fun `version comparison handles unequal segments and pre-releases`() {
        assertTrue(AppUpdateChecker.compareVersions("1.2", "1.1.9") > 0)
        assertTrue(AppUpdateChecker.compareVersions("1.1.1", "1.1.0") > 0)
        assertTrue(AppUpdateChecker.compareVersions("1.2.0", "1.2.0-rc.1") > 0)
        assertTrue(AppUpdateChecker.compareVersions("1.0.9", "1.1.0") < 0)
    }

    @Test
    fun `falls back to release page when no APK asset exists`() {
        val json = """
            {
              "tag_name": "v1.1.1",
              "html_url": "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/tag/v1.1.1",
              "assets": []
            }
        """.trimIndent()

        val outcome = AppUpdateChecker.evaluateRelease(json, currentVersion = "1.1.0")
        val release = (outcome as UpdateOutcome.UpdateAvailable).release
        assertEquals(
            "https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/tag/v1.1.1",
            release.downloadUrl,
        )
    }

    @Test
    fun `invalid JSON or draft release returns expected outcome`() {
        assertTrue(AppUpdateChecker.evaluateRelease("not-json", "1.1.0") is UpdateOutcome.Failed)
        val draft = """{"tag_name":"v1.2.0","draft":true}"""
        assertEquals(UpdateOutcome.NoReleases, AppUpdateChecker.evaluateRelease(draft, "1.1.0"))
    }
}
