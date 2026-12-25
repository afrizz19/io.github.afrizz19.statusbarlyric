package io.github.afrizz19.statusbarlyric.xposed

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import io.github.afrizz19.statusbarlyric.api.TimedWord

/**
 * Word-by-word reveal shared by the experimental AOD and landscape overlays.
 *
 * Hidden words are drawn transparent rather than omitted, so they keep their place:
 * line breaks, centring and box size stay fixed as more of the line appears.
 */
internal object WordReveal {

    /**
     * How many characters of [text], from the start, to show at [positionMs]. Each word
     * appears whole as soon as it starts and the rest of the line stays hidden, so 0 means
     * nothing has been sung yet.
     *
     * Falls back to the whole line when there is no word data, or when the word texts
     * don't join back into [text] (so the offsets can't be trusted).
     */
    fun revealedChars(text: String, words: List<TimedWord>?, positionMs: Long): Int {
        if (words.isNullOrEmpty()) return text.length
        var total = 0
        var revealed = 0
        for (w in words) {
            if (!text.startsWith(w.word, total)) return text.length
            total += w.word.length
            if (w.startMs <= positionMs) revealed = total
        }
        if (total != text.length) return text.length
        return revealed
    }

    /** [text] with everything after the first [chars] characters drawn transparent. */
    fun revealed(text: String, chars: Int): CharSequence {
        if (chars >= text.length) return text
        return SpannableString(text).apply {
            setSpan(
                ForegroundColorSpan(Color.TRANSPARENT),
                chars.coerceAtLeast(0),
                text.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
    }
}
