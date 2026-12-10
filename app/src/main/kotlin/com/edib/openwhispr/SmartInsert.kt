package com.edib.openwhispr

/** Fits a dictation to the text already before the cursor. */
object SmartInsert {
    private val NO_SPACE_SCRIPTS = setOf(
        Character.UnicodeScript.HAN, Character.UnicodeScript.HIRAGANA,
        Character.UnicodeScript.KATAKANA, Character.UnicodeScript.THAI
    )

    /** [before] is the text before the cursor; null means unknown, and [text] comes back unchanged. */
    fun fit(text: String, before: CharSequence?, space: Boolean, capitalize: Boolean): String {
        if (before == null || text.isEmpty()) return text
        var out = text

        if (capitalize && out[0].isLetter()) {
            val prev = before.trimEnd().trimEnd('"', '\'', ')', ']', '”', '’')
            val sentenceStart = prev.isEmpty() || prev.last() in ".!?…" ||
                before.takeLastWhile { it.isWhitespace() }.contains('\n')
            val word = out.takeWhile { it.isLetter() || it == '\'' || it == '’' }
            // shortcut: proper nouns and German nouns can't be told from a sentence start,
            // so they are lowercased mid-sentence; upgrade to a dictionary lookup if that bites.
            val keepCase = word == "I" || word.startsWith("I'") || word.startsWith("I’") ||
                word.drop(1).any { it.isUpperCase() }
            out = when {
                sentenceStart -> out.replaceFirstChar { it.uppercase() }
                keepCase -> out
                else -> out.replaceFirstChar { it.lowercase() }
            }
        }

        if (space && before.isNotEmpty() && !before.last().isWhitespace() && before.last() !in "([{“‘/@#-—" &&
            !out[0].isWhitespace() && out[0] !in ".,;:!?)]}…%" &&
            Character.UnicodeScript.of(out.codePointAt(0)) !in NO_SPACE_SCRIPTS
        ) out = " $out"

        return out
    }
}
