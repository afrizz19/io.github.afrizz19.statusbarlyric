package io.github.afrizz19.statusbarlyric.media

import io.github.afrizz19.statusbarlyric.media.MediaSessionPolicy.SessionCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaSessionPolicyTest {

    @Test
    fun `accepts any dedicated music player regardless of package name`() {
        val players = listOf(
            "com.apple.android.music",
            "com.maxmpz.audioplayer",
            "app.symfonik.music.player",
            "in.krosbits.musicolet",
            "com.aspiro.tidal",
            "app.rvx.android.apps.youtube.music",
            "com.foobar2000.foobar2000",
        )
        for (pkg in players) {
            val idx = MediaSessionPolicy.selectIndex(
                candidates = listOf(
                    SessionCandidate(
                        packageName = pkg,
                        title = "Track",
                        artist = "Artist",
                        playbackState = MediaSessionPolicy.STATE_PLAYING,
                    ),
                ),
                ignoreVideoApps = true,
            )
            assertEquals("expected $pkg to be eligible", 0, idx)
        }
    }

    @Test
    fun `prefers actively playing session and skips non-music or blank artist sessions`() {
        val candidates = listOf(
            SessionCandidate(
                packageName = "com.android.chrome",
                title = "YouTube Video",
                artist = "Channel",
                playbackState = MediaSessionPolicy.STATE_PLAYING,
            ),
            SessionCandidate(
                packageName = "com.spotify.music",
                title = "Paused Track",
                artist = "Artist A",
                playbackState = MediaSessionPolicy.STATE_PAUSED,
            ),
            SessionCandidate(
                packageName = "com.unknown.player",
                title = "Missing Artist",
                artist = "",
                playbackState = MediaSessionPolicy.STATE_PLAYING,
            ),
            SessionCandidate(
                packageName = "in.krosbits.musicolet",
                title = "Active Song",
                artist = "Artist B",
                playbackState = MediaSessionPolicy.STATE_PLAYING,
            ),
        )

        val idx = MediaSessionPolicy.selectIndex(candidates, ignoreVideoApps = true)
        assertEquals(3, idx)
    }

    @Test
    fun `prefers explicit music content type within same playback tier`() {
        val candidates = listOf(
            SessionCandidate(
                packageName = "com.generic.audio",
                title = "Track 1",
                artist = "Artist 1",
                playbackState = MediaSessionPolicy.STATE_PLAYING,
                contentType = MediaSessionPolicy.CONTENT_TYPE_UNKNOWN,
            ),
            SessionCandidate(
                packageName = "com.maxmpz.audioplayer",
                title = "Track 2",
                artist = "Artist 2",
                playbackState = MediaSessionPolicy.STATE_PLAYING,
                contentType = MediaSessionPolicy.CONTENT_TYPE_MUSIC,
            ),
        )

        assertEquals(1, MediaSessionPolicy.selectIndex(candidates, ignoreVideoApps = true))
    }

    @Test
    fun `filters video and speech sessions when ignoreVideoApps is enabled and allows browsers when disabled`() {
        val movieInVlc = SessionCandidate(
            packageName = "org.videolan.vlc",
            title = "Movie.mkv",
            artist = "Studio",
            playbackState = MediaSessionPolicy.STATE_PLAYING,
            contentType = MediaSessionPolicy.CONTENT_TYPE_MOVIE,
        )
        val musicInVlc = movieInVlc.copy(contentType = MediaSessionPolicy.CONTENT_TYPE_MUSIC)
        val chromeAudio = SessionCandidate(
            packageName = "com.android.chrome",
            title = "Track",
            artist = "Artist",
            playbackState = MediaSessionPolicy.STATE_PLAYING,
        )

        assertFalse(MediaSessionPolicy.isEligible(movieInVlc, ignoreVideoApps = true))
        assertTrue(MediaSessionPolicy.isEligible(musicInVlc, ignoreVideoApps = true))
        assertFalse(MediaSessionPolicy.isEligible(chromeAudio, ignoreVideoApps = true))

        assertTrue(MediaSessionPolicy.isEligible(movieInVlc, ignoreVideoApps = false))
        assertTrue(MediaSessionPolicy.isEligible(chromeAudio, ignoreVideoApps = false))
    }

    @Test
    fun `always skips non-media usages and custom blocked packages`() {
        val voiceCall = SessionCandidate(
            packageName = "com.example.dialer",
            title = "Call",
            artist = "Caller",
            playbackState = MediaSessionPolicy.STATE_PLAYING,
            usage = 2, // USAGE_VOICE_COMMUNICATION
        )
        val customBlocked = SessionCandidate(
            packageName = "Com.Example.Podcast",
            title = "Episode 1",
            artist = "Host",
            playbackState = MediaSessionPolicy.STATE_PLAYING,
        )

        assertFalse(MediaSessionPolicy.isEligible(voiceCall, ignoreVideoApps = false))
        assertNull(
            MediaSessionPolicy.selectIndex(
                candidates = listOf(customBlocked),
                ignoreVideoApps = false,
                blockedPackages = setOf("com.example.podcast"),
            ),
        )
    }

    @Test
    fun `resolveSampleTime falls back to current elapsed time for wall-clock or zero timestamps`() {
        val now = 500_000L
        assertEquals(495_000L, MediaSessionPolicy.resolveSampleTime(495_000L, now))
        assertEquals(now, MediaSessionPolicy.resolveSampleTime(0L, now))
        assertEquals(now, MediaSessionPolicy.resolveSampleTime(1_765_000_000_000L, now))
    }

    @Test
    fun `normalizeArtist strips YouTube and Metrolist bullet metadata and Topic suffix`() {
        assertEquals(
            "The Rare Occasions",
            MediaSessionPolicy.normalizeArtist("Song • The Rare Occasions • 2:55"),
        )
        assertEquals(
            "Ricky Montgomery",
            MediaSessionPolicy.normalizeArtist("Ricky Montgomery • 4:10"),
        )
        assertEquals(
            "Ricky Montgomery",
            MediaSessionPolicy.normalizeArtist("Lagu • Ricky Montgomery • 3:02"),
        )
        assertEquals(
            "Artist Name",
            MediaSessionPolicy.normalizeArtist("Video • Artist Name • 1.2M views • 1:02:30"),
        )
        assertEquals(
            "The Rare Occasions",
            MediaSessionPolicy.normalizeArtist("The Rare Occasions - Topic"),
        )
        assertEquals("Jean-Michel Jarre", MediaSessionPolicy.normalizeArtist("Jean-Michel Jarre"))
        assertEquals("1975", MediaSessionPolicy.normalizeArtist("1975"))
        assertEquals("", MediaSessionPolicy.normalizeArtist("2:55"))
    }

    @Test
    fun `normalizeAlbum drops duplicated bullet metadata while keeping real album titles`() {
        assertEquals(
            "",
            MediaSessionPolicy.normalizeAlbum(
                rawAlbum = "Song • The Rare Occasions • 2:55",
                rawArtist = "Song • The Rare Occasions • 2:55",
            ),
        )
        assertEquals(
            "",
            MediaSessionPolicy.normalizeAlbum(
                rawAlbum = "Song • Big Whoop • 2:55",
                rawArtist = "The Rare Occasions",
            ),
        )
        assertEquals(
            "Big Whoop",
            MediaSessionPolicy.normalizeAlbum(
                rawAlbum = "Big Whoop",
                rawArtist = "The Rare Occasions",
            ),
        )
    }
}
