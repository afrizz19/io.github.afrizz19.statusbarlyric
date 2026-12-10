package io.github.afrizz19.statusbarlyric.xposed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotPolicyTest {

    @Test
    fun `visible clock switches to lyric when text is present`() {
        assertEquals(
            SlotPolicy.SlotAction.SHOW_LYRIC,
            SlotPolicy.resolveSlotAction(
                text = "Hello",
                motionLayout = true,
                parentVisible = true,
                qsExpanded = false,
                hiddenByUs = false,
                clockVisible = true,
            ),
        )
    }

    @Test
    fun `already gone clock is left untouched instead of showing duplicate clock later`() {
        assertEquals(
            SlotPolicy.SlotAction.HIDE_LYRIC_ONLY,
            SlotPolicy.resolveSlotAction(
                text = "Hello",
                motionLayout = false,
                parentVisible = true,
                qsExpanded = false,
                hiddenByUs = false,
                clockVisible = false,
            ),
        )
    }

    @Test
    fun `clock already hidden by controller keeps showing lyric`() {
        assertEquals(
            SlotPolicy.SlotAction.SHOW_LYRIC,
            SlotPolicy.resolveSlotAction(
                text = "Next line",
                motionLayout = false,
                parentVisible = true,
                qsExpanded = false,
                hiddenByUs = true,
                clockVisible = false,
            ),
        )
    }

    @Test
    fun `qs expansion restores clock for both MotionLayout and non-MotionLayout slots`() {
        assertEquals(
            SlotPolicy.SlotAction.RESTORE_CLOCK,
            SlotPolicy.resolveSlotAction(
                text = "Hello",
                motionLayout = true,
                parentVisible = true,
                qsExpanded = true,
                hiddenByUs = true,
                clockVisible = false,
            ),
        )
        assertEquals(
            SlotPolicy.SlotAction.RESTORE_CLOCK,
            SlotPolicy.resolveSlotAction(
                text = "Hello",
                motionLayout = false,
                parentVisible = true,
                qsExpanded = true,
                hiddenByUs = true,
                clockVisible = false,
            ),
        )
    }

    @Test
    fun `invisible MotionLayout QS header does not detach clock when collapsed`() {
        assertEquals(
            SlotPolicy.SlotAction.HIDE_LYRIC_ONLY,
            SlotPolicy.resolveSlotAction(
                text = "Hello",
                motionLayout = true,
                parentVisible = false,
                qsExpanded = false,
                hiddenByUs = false,
                clockVisible = true,
            ),
        )
        assertEquals(
            SlotPolicy.SlotAction.RESTORE_CLOCK,
            SlotPolicy.resolveSlotAction(
                text = "Hello",
                motionLayout = true,
                parentVisible = false,
                qsExpanded = false,
                hiddenByUs = true,
                clockVisible = false,
            ),
        )
    }

    @Test
    fun `null text restores clock`() {
        assertEquals(
            SlotPolicy.SlotAction.RESTORE_CLOCK,
            SlotPolicy.resolveSlotAction(
                text = null,
                motionLayout = false,
                parentVisible = true,
                qsExpanded = false,
                hiddenByUs = true,
                clockVisible = false,
            ),
        )
    }

    @Test
    fun `staying expanded does not re-trigger hideLyric on visible clocks`() {
        assertFalse(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = true,
                parentVisible = true,
                qsExpanded = true,
                lastQsExpanded = true,
                hiddenByUs = false,
                clockVisible = true,
            ),
        )
        assertFalse(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = false,
                parentVisible = true,
                qsExpanded = true,
                lastQsExpanded = true,
                hiddenByUs = false,
                clockVisible = true,
            ),
        )
    }

    @Test
    fun `expanding or collapsing QS triggers slot sync for both MotionLayout and Compose slots`() {
        assertTrue(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = true,
                parentVisible = true,
                qsExpanded = true,
                lastQsExpanded = false,
                hiddenByUs = true,
                clockVisible = true,
            ),
        )
        assertTrue(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = false,
                parentVisible = true,
                qsExpanded = true,
                lastQsExpanded = false,
                hiddenByUs = true,
                clockVisible = false,
            ),
        )
        assertTrue(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = false,
                parentVisible = true,
                qsExpanded = false,
                lastQsExpanded = true,
                hiddenByUs = false,
                clockVisible = true,
            ),
        )
    }

    @Test
    fun `invisible MotionLayout header does not trigger sync when clock was never hidden`() {
        assertFalse(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = true,
                parentVisible = false,
                qsExpanded = false,
                lastQsExpanded = false,
                hiddenByUs = false,
                clockVisible = true,
            ),
        )
    }

    @Test
    fun `detached MotionLayout clock staying visible internally does not re-trigger sync`() {
        assertFalse(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = true,
                parentVisible = true,
                qsExpanded = false,
                lastQsExpanded = false,
                hiddenByUs = true,
                clockVisible = true,
            ),
        )
    }

    @Test
    fun `non-MotionLayout clock made visible behind controller back triggers re-hide`() {
        assertTrue(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = false,
                parentVisible = true,
                qsExpanded = false,
                lastQsExpanded = false,
                hiddenByUs = true,
                clockVisible = true,
            ),
        )
    }

    @Test
    fun `gone non-MotionLayout clock with ComposeView sibling targets ComposeView`() {
        assertEquals(
            SlotPolicy.ClockTarget.COMPOSE_SIBLING,
            SlotPolicy.resolveClockTarget(
                motionLayout = false,
                textClockVisible = false,
                hasComposeSibling = true,
            ),
        )
    }

    @Test
    fun `visible non-MotionLayout clock keeps targeting TextView even with ComposeView sibling`() {
        assertEquals(
            SlotPolicy.ClockTarget.TEXT_CLOCK,
            SlotPolicy.resolveClockTarget(
                motionLayout = false,
                textClockVisible = true,
                hasComposeSibling = true,
            ),
        )
    }

    @Test
    fun `gone non-MotionLayout clock without ComposeView sibling stays on TextView`() {
        assertEquals(
            SlotPolicy.ClockTarget.TEXT_CLOCK,
            SlotPolicy.resolveClockTarget(
                motionLayout = false,
                textClockVisible = false,
                hasComposeSibling = false,
            ),
        )
    }

    @Test
    fun `MotionLayout slot always targets TextView clock`() {
        assertEquals(
            SlotPolicy.ClockTarget.TEXT_CLOCK,
            SlotPolicy.resolveClockTarget(
                motionLayout = true,
                textClockVisible = false,
                hasComposeSibling = true,
            ),
        )
    }

    @Test
    fun `hidden ancestor MotionLayout header is not treated as expanded even when R8 strips getProgress`() {
        assertFalse(
            SlotPolicy.isMotionHeaderExpanded(
                parentShown = false,
                parentAlpha = 1f,
                motionProgress = null,
            ),
        )
        assertFalse(
            SlotPolicy.isMotionHeaderExpanded(
                parentShown = true,
                parentAlpha = 0f,
                motionProgress = null,
            ),
        )
    }

    @Test
    fun `shown MotionLayout header uses progress when present and defaults to expanded when R8-stripped`() {
        assertFalse(
            SlotPolicy.isMotionHeaderExpanded(
                parentShown = true,
                parentAlpha = 1f,
                motionProgress = 0.0f,
            ),
        )
        assertTrue(
            SlotPolicy.isMotionHeaderExpanded(
                parentShown = true,
                parentAlpha = 1f,
                motionProgress = 0.75f,
            ),
        )
        assertTrue(
            SlotPolicy.isMotionHeaderExpanded(
                parentShown = true,
                parentAlpha = 1f,
                motionProgress = null,
            ),
        )
    }
}
