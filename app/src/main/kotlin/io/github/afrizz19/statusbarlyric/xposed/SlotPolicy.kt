package io.github.afrizz19.statusbarlyric.xposed

/**
 * Pure per-slot visibility decision logic extracted from [LyricController] so it can be
 * unit-tested on the JVM without Android/Xposed runtime classes.
 */
internal object SlotPolicy {

    enum class SlotAction { SHOW_LYRIC, HIDE_LYRIC_ONLY, RESTORE_CLOCK }

    enum class ClockTarget { TEXT_CLOCK, COMPOSE_SIBLING }

    fun resolveSlotAction(
        text: String?,
        motionLayout: Boolean,
        qsExpanded: Boolean,
        hiddenByUs: Boolean,
        clockVisible: Boolean,
    ): SlotAction = when {
        text == null -> SlotAction.RESTORE_CLOCK
        motionLayout && qsExpanded -> SlotAction.RESTORE_CLOCK
        !hiddenByUs && !clockVisible -> SlotAction.HIDE_LYRIC_ONLY
        else -> SlotAction.SHOW_LYRIC
    }

    fun resolveClockTarget(
        motionLayout: Boolean,
        textClockVisible: Boolean,
        hasComposeSibling: Boolean,
    ): ClockTarget = if (!motionLayout && !textClockVisible && hasComposeSibling) {
        ClockTarget.COMPOSE_SIBLING
    } else {
        ClockTarget.TEXT_CLOCK
    }

    fun shouldSyncSlot(
        text: String?,
        motionLayout: Boolean,
        qsExpanded: Boolean,
        lastQsExpanded: Boolean,
        hiddenByUs: Boolean,
        clockVisible: Boolean,
    ): Boolean {
        if (text == null) return false
        if (motionLayout && qsExpanded != lastQsExpanded) return true
        // When Quick Settings is expanded in MotionLayout, the header clock is intentionally
        // visible — do not re-trigger hideLyric on every tick while it fades out.
        if (motionLayout && qsExpanded) return false
        return (!hiddenByUs || !motionLayout) && clockVisible
    }
}
