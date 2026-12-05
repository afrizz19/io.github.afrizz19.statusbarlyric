package io.github.afrizz19.statusbarlyric.api

/**
 * Strips interleaved Chinese translation lines out of a bilingual lyric.
 *
 * Some lrcmux sources (KuGou especially) return each sung line immediately followed by a
 * Chinese rendering of it, sharing the same stretch of the track:
 *
 * ```
 * 15092-17042  No smoke with no fire
 * 17042-18032  <Chinese translation of the line above>   <- not sung
 * 18032-20942  No silence if there's no sound
 * ```
 *
 * In the status bar that reads as the lyric flickering into Chinese between every line.
 *
 * Dropping the translations also *improves* the timing: a line's display end comes from the
 * next line's start ([io.github.afrizz19.statusbarlyric.sync.LyricSyncEngine]), so the English line now
 * stays up across the slot the translation occupied instead of being replaced by it. Its
 * `sungEndMs` is untouched, so the karaoke sweep still completes on the real vocal end and
 * then simply holds — the same thing it does through an instrumental gap.
 */
object TranslationFilter {

    /**
     * @return [lines] without its translation lines, or [lines] unchanged when the track
     *         doesn't look bilingual.
     */
    fun strip(lines: List<SyncedLine>): List<SyncedLine> {
        if (lines.isEmpty()) return lines

        val han = lines.count { isHanDominant(it.text) }
        if (han == 0) return lines

        // A Chinese track is mostly Han lines (even with an English hook/chorus or stage
        // directions), and stripping those would drop the song's actual lyrics. Only read Han
        // lines as translations when non-Han lines make up at least half as many lines as Han.
        val other = lines.size - han
        if (other * 2 < han) return lines

        return lines.filterNot { isHanDominant(it.text) }
    }

    /**
     * Whether [text] is Chinese rather than a Latin line that happens to contain a Han
     * character, or a Japanese/Korean line using Kanji/Hanja alongside Kana/Hangul.
     */
    internal fun isHanDominant(text: String): Boolean {
        var han = 0
        var latin = 0
        for (c in text) {
            when {
                isKanaOrHangul(c) -> return false
                isHan(c) -> han++
                isLatinLetter(c) -> latin++
            }
        }
        return han > 0 && han >= latin
    }

    private fun isLatinLetter(c: Char): Boolean =
        c in 'A'..'Z' || c in 'a'..'z' || (c.code in 0x00C0..0x024F && c.isLetter())

    private fun isKanaOrHangul(c: Char): Boolean {
        val cp = c.code
        return cp in 0x3040..0x30FF || // Hiragana & Katakana
            cp in 0x31F0..0x31FF ||    // Katakana Phonetic Extensions
            cp in 0xAC00..0xD7AF ||    // Hangul Syllables
            cp in 0x1100..0x11FF ||    // Hangul Jamo
            cp in 0x3130..0x318F       // Hangul Compatibility Jamo
    }

    /** Code points rather than char literals, to keep this file pure ASCII. */
    private fun isHan(c: Char): Boolean {
        val cp = c.code
        return cp in 0x4E00..0x9FFF ||  // CJK Unified Ideographs
            cp in 0x3400..0x4DBF ||     // Unified Ideographs Extension A
            cp in 0xF900..0xFAFF        // Compatibility Ideographs
    }
}
