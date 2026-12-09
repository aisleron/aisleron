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

package com.aisleron.domain.shoppinglist

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class ProductSearchQueryTest {

    @ParameterizedTest
    @CsvSource(
        "'  Crème   FRAÎCHE ', 'creme,fraiche'",
        "'Crème fraîche', 'creme,fraiche'",
        "'Crème fraîche', 'creme,fraiche'",
        "'Crème　fraîche', 'creme,fraiche'",
        "'Pâté', 'pate'"
    )
    fun tokens_SplitOnAnyWhitespaceAndNormalized(query: String, expected: String) {
        assertEquals(expected.split(","), ProductSearchQuery(query).tokens)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   ", "  "])
    fun isBlank_BlankQuery_TrueAndMatchesEverything(query: String) {
        val searchQuery = ProductSearchQuery(query)

        assertTrue(searchQuery.isBlank)
        assertTrue(searchQuery.matches("Bread"))
    }

    @ParameterizedTest
    @CsvSource(
        "Crème fraîche, creme",
        "Crème fraîche, FRAICHE",
        "creme fraiche, Crème",
        "Pâté de campagne, PÂTÉ",
        "Crème fraîche, fraiche creme",
        "Crème fraîche, 'fraiche creme'",
        "Crème fraîche, '  fraî   crè '",
        "Pâté de campagne, campagne pate",
        "Œufs frais, oeufs",
        "Kırmızı biber, kirmizi"
    )
    fun matches_AllWordsPresent_True(name: String, query: String) {
        assertTrue(ProductSearchQuery(query).matches(name))
    }

    @ParameterizedTest
    @CsvSource(
        "Crème fraîche, cremes",
        "Crème fraîche, fraiche beurre",
        "Bread, milk",
        "ガム, カム",
        "мой, мои"
    )
    fun matches_WordMissing_False(name: String, query: String) {
        assertFalse(ProductSearchQuery(query).matches(name))
    }
}
