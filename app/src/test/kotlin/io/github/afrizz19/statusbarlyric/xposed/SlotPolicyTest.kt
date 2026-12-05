package io.github.afrizz19.statusbarlyric.xposed

import org.junit.Assert.assertEquals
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
}
