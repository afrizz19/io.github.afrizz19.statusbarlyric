package io.github.afrizz19.statusbarlyric.media

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaSessionReaderAnchorTest {

    @Test
    fun `rejects mid-song bogus zero position after track settles`() {
        val tracker = MediaSessionReader.PositionAnchorTracker()
        val key = "app.revanced.android.apps.youtube.music|Artist|Song"

        tracker.anchorFor(key, reported = 0L, reportedAt = 1_000L, isPlaying = true, nowElapsed = 1_000L)
        tracker.anchorFor(key, reported = 60_000L, reportedAt = 61_000L, isPlaying = true, nowElapsed = 61_000L)

        // YT Music republishes position=0 with lastPositionUpdateTime=now mid-song
        val anchored = tracker.anchorFor(
            key,
            reported = 0L,
            reportedAt = 62_000L,
            isPlaying = true,
            nowElapsed = 62_000L,
        )
        assertEquals(60_000L, anchored.positionMs)
        assertEquals(61_000L, anchored.sampledAt)
    }

    @Test
    fun `accepts zero position during track transition settle window`() {
        val tracker = MediaSessionReader.PositionAnchorTracker()

        // Metadata changes to Song B while PlaybackState still briefly holds Song A's 210s position
        val songB = "com.spotify.music|Artist|Song B"
        val initial = tracker.anchorFor(
            songB,
            reported = 210_000L,
            reportedAt = 100_000L,
            isPlaying = true,
            nowElapsed = 100_000L,
        )
        assertEquals(210_000L, initial.positionMs)

        // 400 ms later PlaybackState catches up to Song B's start
        val settled = tracker.anchorFor(
            songB,
            reported = 200L,
            reportedAt = 100_400L,
            isPlaying = true,
            nowElapsed = 100_400L,
        )
        assertEquals(200L, settled.positionMs)
        assertEquals(100_400L, settled.sampledAt)
    }

    @Test
    fun `honors genuine backwards seek into middle of song`() {
        val tracker = MediaSessionReader.PositionAnchorTracker()
        val key = "com.spotify.music|Artist|Song"

        tracker.anchorFor(key, reported = 120_000L, reportedAt = 10_000L, isPlaying = true, nowElapsed = 10_000L)
        val seeked = tracker.anchorFor(
            key,
            reported = 25_000L,
            reportedAt = 15_000L,
            isPlaying = true,
            nowElapsed = 15_000L,
        )
        assertEquals(25_000L, seeked.positionMs)
        assertEquals(15_000L, seeked.sampledAt)
    }

    @Test
    fun `resets anchor when switching between different player packages playing same song`() {
        val tracker = MediaSessionReader.PositionAnchorTracker()
        tracker.anchorFor(
            trackKey = "com.spotify.music|Artist|Song",
            reported = 80_000L,
            reportedAt = 100_000L,
            isPlaying = true,
            nowElapsed = 100_000L,
        )

        val switched = tracker.anchorFor(
            trackKey = "com.maxmpz.audioplayer|Artist|Song",
            reported = 0L,
            reportedAt = 105_000L,
            isPlaying = true,
            nowElapsed = 105_000L,
        )
        assertEquals(0L, switched.positionMs)
        assertEquals(105_000L, switched.sampledAt)
    }
}
