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

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class StringExtTest {

    @ParameterizedTest
    @CsvSource(
        "Pâté, pate",
        "CRÈME BRÛLÉE, creme brulee",
        "Jalapeño, jalapeno",
        "Çà et là, ca et la",
        "Plain, plain",
        "Œufs, oeufs",
        "Ex Æquo, ex aequo",
        "Straße, strasse",
        "Smør, smor",
        "Łódź, lodz",
        "Kırmızı İSOT, kirmizi isot",
        // Combining marks in non-Latin scripts change the word, so they are kept:
        // Cyrillic short i (й), Japanese dakuten (ガ), Tamil vowel sign and pulli
        "Мой, мой",
        "ガム, ガム",
        "பால், பால்"
    )
    fun normalizeForSearch_ReturnsComparableForm(input: String, expected: String) {
        assertEquals(expected, input.normalizeForSearch())
    }
}
