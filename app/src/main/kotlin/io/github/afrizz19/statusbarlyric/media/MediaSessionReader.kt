package io.github.afrizz19.statusbarlyric.media

import android.content.ComponentName
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.util.Log
import io.github.afrizz19.statusbarlyric.prefs.LyricPrefs

/**
 * Reads the currently playing track from active media sessions.
 *
 * Inside the SystemUI process (where the Xposed hook runs) SystemUI already holds
 * MEDIA_CONTENT_CONTROL, so [notificationListener] can be left null and
 * `getActiveSessions(null)` works without NotificationListenerService.
 */
class MediaSessionReader(
    context: Context,
    private val notificationListener: ComponentName? = null,
) {

    private val sessionManager: MediaSessionManager? =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager

    private var cachedBlockedRaw: String? = null
    private var cachedBlockedSet: Set<String> = emptySet()

    /**
     * Picks the highest-priority active session (preferring actively playing music with valid
     * title and artist metadata), or null if no eligible session is active.
     */
    fun readActiveTrack(
        ignoreVideoApps: Boolean = LyricPrefs.DEF_IGNORE_VIDEO_APPS,
        blockedPackagesRaw: String = "",
    ): TrackInfo? {
        val manager = sessionManager ?: return null
        val controllers = try {
            manager.getActiveSessions(notificationListener)
        } catch (e: SecurityException) {
            Log.w(TAG, "Not permitted to read media sessions", e)
            return null
        }
        if (controllers.isEmpty()) return null

        val blocked = resolveBlockedSet(blockedPackagesRaw)
        val candidates = controllers.map { it.toCandidate() }
        val chosenIdx = MediaSessionPolicy.selectIndex(
            candidates = candidates,
            ignoreVideoApps = ignoreVideoApps,
            blockedPackages = blocked,
        ) ?: return null

        return controllers[chosenIdx].toTrackInfo()
    }

    private fun resolveBlockedSet(raw: String): Set<String> {
        if (raw != cachedBlockedRaw) {
            cachedBlockedRaw = raw
            cachedBlockedSet = LyricPrefs.parsePackageList(raw)
        }
        return cachedBlockedSet
    }

    private fun MediaController.toCandidate(): MediaSessionPolicy.SessionCandidate {
        val meta = try { metadata } catch (_: RuntimeException) { null }
        val state = try { playbackState } catch (_: RuntimeException) { null }
        val attrs = try { playbackInfo?.audioAttributes } catch (_: RuntimeException) { null }

        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = meta?.readArtist().orEmpty()
        return MediaSessionPolicy.SessionCandidate(
            packageName = packageName.orEmpty(),
            title = title,
            artist = artist,
            playbackState = state?.state ?: PlaybackState.STATE_NONE,
            contentType = attrs?.contentType ?: AudioAttributes.CONTENT_TYPE_UNKNOWN,
            usage = attrs?.usage ?: AudioAttributes.USAGE_MEDIA,
        )
    }

    private fun MediaMetadata.readRawArtist(): String =
        getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?.takeIf { it.isNotBlank() }
            ?: getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty()

    private fun MediaMetadata.readArtist(): String =
        MediaSessionPolicy.normalizeArtist(readRawArtist())

    private fun MediaController.toTrackInfo(): TrackInfo? {
        val metadata = try { metadata } catch (_: RuntimeException) { return null } ?: return null
        val state = try { playbackState } catch (_: RuntimeException) { null }

        val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val rawArtist = metadata.readRawArtist()
        val artist = MediaSessionPolicy.normalizeArtist(rawArtist)
        val album = MediaSessionPolicy.normalizeAlbum(
            rawAlbum = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty(),
            rawArtist = rawArtist,
        )
        val duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION)

        if (title.isBlank() || artist.isBlank()) return null

        val isPlaying = state?.state == PlaybackState.STATE_PLAYING
        val speed = state?.playbackSpeed ?: 1f
        val now = SystemClock.elapsedRealtime()
        val pkg = packageName.orEmpty()
        val trackKey = "$pkg|${artist.trim()}|${title.trim()}"
        val reportedAt = MediaSessionPolicy.resolveSampleTime(
            reportedAt = state?.lastPositionUpdateTime ?: 0L,
            nowElapsed = now,
        )
        val anchor = anchorTracker.anchorFor(
            trackKey = trackKey,
            reported = (state?.position ?: 0L).coerceAtLeast(0),
            reportedAt = reportedAt,
            isPlaying = isPlaying,
            speed = speed,
            nowElapsed = now,
        )

        return TrackInfo(
            packageName = pkg,
            title = title.trim(),
            artist = artist.trim(),
            album = album.trim(),
            durationMs = duration.coerceAtLeast(0),
            positionMs = anchor.positionMs,
            isPlaying = isPlaying,
            positionSampledAt = anchor.sampledAt,
            speed = speed,
        )
    }

    private val anchorTracker = PositionAnchorTracker()

    internal data class Anchor(val positionMs: Long, val sampledAt: Long)

    /**
     * Chooses the (position, sample time) pair to extrapolate from.
     *
     * YouTube Music (and ReVanced) keep republishing `position=0` mid-song while moving
     * `lastPositionUpdateTime` up to now. Taken at face value that repeatedly drags the
     * estimate back to the start of the track, which is what makes lines show up late or
     * jump backwards.
     *
     * The tell is specific: a position at (or next to) zero while we are already well
     * into the song *and* past the initial track-transition settle window (in case a
     * player updated `MediaMetadata` before resetting `PlaybackState.position` to 0).
     */
    internal class PositionAnchorTracker {
        private var anchorTrackKey: String? = null
        private var anchorTrackFirstSeenAt = 0L
        private var anchorPosition = 0L
        private var anchorAt = 0L

        fun anchorFor(
            trackKey: String,
            reported: Long,
            reportedAt: Long,
            isPlaying: Boolean,
            speed: Float = 1f,
            nowElapsed: Long,
        ): Anchor {
            if (trackKey != anchorTrackKey) {
                anchorTrackKey = trackKey
                anchorTrackFirstSeenAt = nowElapsed
                anchorPosition = reported
                anchorAt = reportedAt
                return Anchor(reported, reportedAt)
            }

            val rate = if (speed > 0f) speed else 1f
            val expected = if (isPlaying) {
                anchorPosition + ((nowElapsed - anchorAt).coerceAtLeast(0) * rate).toLong()
            } else {
                anchorPosition
            }

            // Allow position=0 shortly after a track key change so a metadata-before-state
            // update doesn't lock the new track onto the previous track's ending position.
            val settled = (nowElapsed - anchorTrackFirstSeenAt) > TRACK_SETTLE_MS

            // "Rewound to the very start" while playback never stopped and we were minutes in:
            // that isn't a seek, it's a stale republish.
            val bogus = settled &&
                isPlaying &&
                reported <= NEAR_ZERO_MS &&
                expected > BOGUS_REWIND_MS

            if (!bogus) {
                anchorPosition = reported
                anchorAt = reportedAt
            }
            return Anchor(anchorPosition, anchorAt)
        }
    }

    companion object {
        private const val TAG = "MediaSessionReader"

        /** A reported position this close to zero counts as "the very start". */
        private const val NEAR_ZERO_MS = 1500L

        /** How far into the track we must be before a jump to zero is treated as stale. */
        private const val BOGUS_REWIND_MS = 5000L

        /** Grace period after a track change before treating position=0 as bogus. */
        private const val TRACK_SETTLE_MS = 2500L
    }
}
