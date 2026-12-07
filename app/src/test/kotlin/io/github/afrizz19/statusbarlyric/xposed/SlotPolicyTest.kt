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
                qsExpanded = false,
                hiddenByUs = true,
                clockVisible = false,
            ),
        )
    }

    @Test
    fun `qs expansion in MotionLayout restores header clock`() {
        assertEquals(
            SlotPolicy.SlotAction.RESTORE_CLOCK,
            SlotPolicy.resolveSlotAction(
                text = "Hello",
                motionLayout = true,
                qsExpanded = true,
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
                qsExpanded = false,
                hiddenByUs = true,
                clockVisible = false,
            ),
        )
    }

    @Test
    fun `staying expanded in MotionLayout does not re-trigger hideLyric on visible header clock`() {
        assertFalse(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = true,
                qsExpanded = true,
                lastQsExpanded = true,
                hiddenByUs = false,
                clockVisible = true,
            ),
        )
    }

    @Test
    fun `expanding or collapsing MotionLayout triggers slot sync`() {
        assertTrue(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = true,
                qsExpanded = true,
                lastQsExpanded = false,
                hiddenByUs = true,
                clockVisible = true,
            ),
        )
        assertTrue(
            SlotPolicy.shouldSyncSlot(
                text = "Hello",
                motionLayout = true,
                qsExpanded = false,
                lastQsExpanded = true,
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
}
