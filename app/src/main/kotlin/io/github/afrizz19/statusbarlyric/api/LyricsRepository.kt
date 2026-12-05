package io.github.afrizz19.statusbarlyric.api

/**
 * Fetches synced lyrics from lrcmux, which provides both line-level and word-level
 * (karaoke) timing when available.
 */
class LyricsRepository(
    private val client: LrcMuxApiClient = LrcMuxApiClient(),
) {

    /**
     * @param durationMs track length in milliseconds, 0 if unknown. Improves lrcmux matching.
     * @return the result, or null on any failure (network, non-200, empty, parse).
     */
    fun fetchLyrics(
        artist: String,
        title: String,
        album: String = "",
        durationMs: Long = 0L,
    ): LyricsResult? = (fetchLyricsOutcome(artist, title, album, durationMs) as? LrcMuxApiClient.FetchOutcome.Found)?.result

    /**
     * Fetches lyrics and applies [TranslationFilter], preserving whether an empty result
     * came from the provider ([LrcMuxApiClient.FetchOutcome.Empty]) or a transient failure.
     */
    fun fetchLyricsOutcome(
        artist: String,
        title: String,
        album: String = "",
        durationMs: Long = 0L,
    ): LrcMuxApiClient.FetchOutcome {
        return when (val outcome = client.fetchLyricsOutcome(artist, title, album, durationMs)) {
            is LrcMuxApiClient.FetchOutcome.Found -> {
                val result = outcome.result
                // Applied here rather than in the client: a bilingual result is a property of the
                // lyric, not of the provider.
                val stripped = TranslationFilter.strip(result.lines)
                val filtered = if (stripped.size == result.lines.size) result else result.copy(lines = stripped)
                if (filtered.lines.isEmpty()) LrcMuxApiClient.FetchOutcome.Empty
                else LrcMuxApiClient.FetchOutcome.Found(filtered)
            }
            LrcMuxApiClient.FetchOutcome.Empty -> LrcMuxApiClient.FetchOutcome.Empty
            LrcMuxApiClient.FetchOutcome.Failed -> LrcMuxApiClient.FetchOutcome.Failed
        }
    }
}
