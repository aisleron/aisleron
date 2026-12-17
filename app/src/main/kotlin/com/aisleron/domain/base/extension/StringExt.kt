/*
 * Copyright (C) 2026 aisleron.com
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.aisleron.domain.base.extension

import java.text.Normalizer
import java.util.Locale

/** Latin letters that have no canonical decomposition, mapped to their plain-letter equivalent. */
private val LATIN_FOLDS = mapOf(
    'œ'.code to "oe",
    'æ'.code to "ae",
    'ß'.code to "ss",
    'ø'.code to "o",
    'ł'.code to "l",
    'đ'.code to "d",
    'ð'.code to "d",
    'þ'.code to "th",
    'ı'.code to "i"
)

private fun isCombiningMark(codePoint: Int): Boolean =
    when (Character.getType(codePoint).toByte()) {
        Character.NON_SPACING_MARK,
        Character.COMBINING_SPACING_MARK,
        Character.ENCLOSING_MARK -> true

        else -> false
    }

/**
 * Returns a version of this string suitable for search comparisons:
 * Latin diacritics (accents) are removed, Latin letters without a decomposition
 * (such as œ, ß or ø) are folded to plain letters, and the text is lower-cased,
 * so that "Pâté", "pate" and "PATE" all normalize to "pate", and "Œufs" to "oeufs".
 *
 * Combining marks in other scripts (Cyrillic й, Japanese dakuten, Tamil vowel signs...)
 * change the meaning of the word, so they are kept.
 */
fun String.normalizeForSearch(): String {
    val decomposed = Normalizer.normalize(this, Normalizer.Form.NFD).lowercase(Locale.ROOT)

    val folded = buildString(decomposed.length) {
        var previousBaseIsLatin = false
        var i = 0
        while (i < decomposed.length) {
            val codePoint = decomposed.codePointAt(i)
            i += Character.charCount(codePoint)

            if (isCombiningMark(codePoint)) {
                // Drop accents on Latin letters, keep meaningful marks in other scripts
                if (!previousBaseIsLatin) appendCodePoint(codePoint)
                continue
            }

            previousBaseIsLatin =
                Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.LATIN

            LATIN_FOLDS[codePoint]?.let { append(it) } ?: appendCodePoint(codePoint)
        }
    }

    // Recompose the marks that were kept, so a query can't match half of a letter
    // (e.g. "мои" must not match "мой", whose й decomposes to и + breve)
    return Normalizer.normalize(folded, Normalizer.Form.NFC)
}
