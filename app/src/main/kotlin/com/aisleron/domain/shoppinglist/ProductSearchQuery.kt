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

import com.aisleron.domain.base.extension.normalizeForSearch

/**
 * A product name search: the query is split into words, and a name matches when it
 * contains every word, in any order, ignoring case and accents (see [normalizeForSearch]).
 * "fraiche CREME" matches "Crème fraîche". A blank query matches every name.
 */
class ProductSearchQuery(query: String) {

    /** The normalized words of the query; empty when the query is blank. */
    val tokens: List<String> =
        query.normalizeForSearch().split(WORD_SEPARATOR).filter { it.isNotEmpty() }

    val isBlank: Boolean get() = tokens.isEmpty()

    fun matches(name: String): Boolean {
        if (isBlank) return true
        val normalizedName = name.normalizeForSearch()
        return tokens.all { normalizedName.contains(it) }
    }

    private companion object {
        /** ASCII whitespace plus Unicode spaces such as U+00A0, U+202F or U+3000. */
        val WORD_SEPARATOR = "[\\s\\p{Z}]+".toRegex()
    }
}
