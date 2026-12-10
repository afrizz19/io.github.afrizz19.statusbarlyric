package io.github.afrizz19.statusbarlyric.media

import java.util.Locale

/**
 * Pure media-session filtering and selection policy extracted from [MediaSessionReader]
 * so it can be unit-tested on the JVM without Android framework classes.
 */
internal object MediaSessionPolicy {

    // Mirror Android AudioAttributes / PlaybackState constants for JVM unit tests.
    const val STATE_NONE = 0
    const val STATE_STOPPED = 1
    const val STATE_PAUSED = 2
    const val STATE_PLAYING = 3
    const val STATE_FAST_FORWARDING = 4
    const val STATE_REWINDING = 5
    const val STATE_BUFFERING = 6
    const val STATE_ERROR = 7
    const val STATE_SKIPPING_TO_PREVIOUS = 9
    const val STATE_SKIPPING_TO_NEXT = 10
    const val STATE_SKIPPING_TO_QUEUE_ITEM = 11

    const val CONTENT_TYPE_UNKNOWN = 0
    const val CONTENT_TYPE_SPEECH = 1
    const val CONTENT_TYPE_MUSIC = 2
    const val CONTENT_TYPE_MOVIE = 3
    const val CONTENT_TYPE_SONIFICATION = 4

    const val USAGE_UNKNOWN = 0
    const val USAGE_MEDIA = 1

    /** Browsers and video apps skipped when [ignoreVideoApps] is enabled. */
    val DEFAULT_NON_MUSIC_PACKAGES: Set<String> = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
        "org.mozilla.firefox",
        "org.mozilla.firefox_beta",
        "org.mozilla.fenix",
        "com.brave.browser",
        "com.microsoft.emmx",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.sec.android.app.sbrowser",
        "com.vivaldi.browser",
        "com.duckduckgo.mobile.android",
        "org.cromite.cromite",
        "app.vanadium.browser",
        "com.google.android.youtube",
        "app.revanced.android.youtube",
        "app.rvx.android.youtube",
        "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill",
        "com.instagram.android",
        "com.netflix.mediaclient",
        "tv.twitch.android.app",
        "com.amazon.avod.thirdpartyclient",
        "com.disney.disneyplus",
        "com.mxtech.videoplayer.ad",
        "com.mxtech.videoplayer.pro",
        "com.google.android.videos",
        "tv.danmaku.bili",
    )

    data class SessionCandidate(
        val packageName: String,
        val title: String,
        val artist: String,
        val playbackState: Int,
        val contentType: Int = CONTENT_TYPE_UNKNOWN,
        val usage: Int = USAGE_MEDIA,
    )

    fun isEligible(
        candidate: SessionCandidate,
        ignoreVideoApps: Boolean,
        blockedPackages: Set<String> = emptySet(),
    ): Boolean {
        val pkg = candidate.packageName.trim().lowercase(Locale.ROOT)
        if (pkg.isEmpty()) return false
        if (pkg in blockedPackages) return false
        // Lyrics lookup requires both title and artist; skipping blank artists stops
        // untagged video tabs from preempting a real player or polluting track keys.
        if (candidate.title.isBlank() || candidate.artist.isBlank()) return false
        if (candidate.usage != USAGE_MEDIA && candidate.usage != USAGE_UNKNOWN) return false
        if (ignoreVideoApps) {
            if (pkg in DEFAULT_NON_MUSIC_PACKAGES) return false
            if (
                candidate.contentType == CONTENT_TYPE_MOVIE ||
                candidate.contentType == CONTENT_TYPE_SPEECH ||
                candidate.contentType == CONTENT_TYPE_SONIFICATION
            ) {
                return false
            }
        }
        return true
    }

    /**
     * Picks the best eligible session, keeping [candidates] order (most recently active first)
     * within the same priority tier.
     */
    fun selectIndex(
        candidates: List<SessionCandidate>,
        ignoreVideoApps: Boolean,
        blockedPackages: Set<String> = emptySet(),
    ): Int? {
        var bestIdx: Int? = null
        var bestScore = Int.MIN_VALUE
        candidates.forEachIndexed { index, candidate ->
            if (!isEligible(candidate, ignoreVideoApps, blockedPackages)) return@forEachIndexed
            val score = priorityScore(candidate)
            if (score > bestScore) {
                bestScore = score
                bestIdx = index
            }
        }
        return bestIdx
    }

    /**
     * Guards against third-party players reporting `System.currentTimeMillis()` (wall clock) or
     * zero instead of the `SystemClock.elapsedRealtime()` baseline required by `PlaybackState`.
     */
    fun resolveSampleTime(
        reportedAt: Long,
        nowElapsed: Long,
        maxSkewMs: Long = MAX_CLOCK_SKEW_MS,
    ): Long = if (reportedAt in 1L..(nowElapsed + maxSkewMs)) reportedAt else nowElapsed

    private fun priorityScore(candidate: SessionCandidate): Int {
        val stateTier = when (candidate.playbackState) {
            STATE_PLAYING -> 30
            STATE_BUFFERING,
            STATE_FAST_FORWARDING,
            STATE_REWINDING,
            STATE_SKIPPING_TO_PREVIOUS,
            STATE_SKIPPING_TO_NEXT,
            STATE_SKIPPING_TO_QUEUE_ITEM -> 20
            STATE_PAUSED -> 10
            else -> 0
        }
        val contentTier = when (candidate.contentType) {
            CONTENT_TYPE_MUSIC -> 2
            CONTENT_TYPE_UNKNOWN -> 1
            else -> 0
        }
        return stateTier + contentTier
    }

    /**
     * Cleans UI subtitle metadata that InnerTube / Media3 players (such as Metrolist) embed in
     * `METADATA_KEY_ARTIST`, e.g. `"Song • The Rare Occasions • 2:55"` -> `"The Rare Occasions"`,
     * and strips YouTube `" - Topic"` channel suffixes.
     */
    fun normalizeArtist(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""

        val segments = if (trimmed.contains('•') || trimmed.contains('·')) {
            trimmed.split('•', '·')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        } else {
            listOf(trimmed)
        }

        if (segments.size == 1) {
            val single = stripTopicSuffix(segments[0])
            return if (isNonArtistSegment(single, hasOtherSegments = false)) "" else single
        }

        val cleaned = segments.filterNot { isNonArtistSegment(it, hasOtherSegments = true) }
        if (cleaned.isEmpty()) return ""

        val afterLeadingType = if (
            cleaned.size > 1 &&
            cleaned.first().lowercase(Locale.ROOT) in MEDIA_TYPE_PREFIXES
        ) {
            cleaned.drop(1)
        } else {
            cleaned
        }

        val artist = stripTopicSuffix(afterLeadingType.firstOrNull().orEmpty())
        return artist.ifEmpty { stripTopicSuffix(trimmed) }
    }

    /** Drops subtitle strings that mirror `artist` or carry bullet timestamps from `album`. */
    fun normalizeAlbum(rawAlbum: String, rawArtist: String): String {
        val trimmed = rawAlbum.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed == rawArtist.trim()) return ""
        if (trimmed.contains('•') || trimmed.contains('·')) {
            val parts = trimmed.split('•', '·').map { it.trim() }.filter { it.isNotEmpty() }
            if (parts.any { isNonArtistSegment(it, hasOtherSegments = true) || it.lowercase(Locale.ROOT) in MEDIA_TYPE_PREFIXES }) {
                return ""
            }
        }
        return trimmed
    }

    private fun stripTopicSuffix(value: String): String =
        value.replace(TOPIC_SUFFIX_REGEX, "").trim()

    private fun isNonArtistSegment(segment: String, hasOtherSegments: Boolean): Boolean {
        if (DURATION_REGEX.matches(segment)) return true
        if (VIEW_COUNT_REGEX.matches(segment)) return true
        if (hasOtherSegments && YEAR_REGEX.matches(segment)) return true
        return false
    }

    private val DURATION_REGEX = Regex("""^\d{1,2}(:\d{2}){1,2}$""")
    private val YEAR_REGEX = Regex("""^(19|20)\d{2}$""")
    private val VIEW_COUNT_REGEX = Regex(
        """^[\d.,]+\s*(?:[KMBkmb]|rb|jt|тыс\.?|млн)?\s*(?:views?|plays?|streams?|listeners?|ditonton|diputar|x\s+ditonton|x\s+diputar|reproducciones|vues|aufrufe|회|回).*$""",
        RegexOption.IGNORE_CASE,
    )
    private val TOPIC_SUFFIX_REGEX = Regex("""\s+-\s+topic$""", RegexOption.IGNORE_CASE)
    private val MEDIA_TYPE_PREFIXES = setOf(
        "song", "video", "music", "audio", "track", "single", "ep", "album", "podcast", "episode", "live",
        "lagu", "musik", "titel", "canción", "cancion", "música", "musica", "chanson", "titre", "musique",
        "brano", "canzone", "песня", "видео", "аудио", "трек", "музыка", "曲", "楽曲", "音楽", "動画",
        "歌曲", "音乐", "视频", "노래", "음악", "동영상", "bài hát", "เพลง", "şarkı", "utwór",
        "skladba", "píseň", "kappale", "låt", "sang", "nummer", "dal", "cântec", "пісня",
    )

    private const val MAX_CLOCK_SKEW_MS = 1_000L
}
