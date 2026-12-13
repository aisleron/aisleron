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

package com.aisleron.data.sync

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

interface SupabaseClientFactory {
    fun create(url: String, key: String): SupabaseClient
}

// The real implementation that holds the inline logic
class SupabaseClientFactoryImpl : SupabaseClientFactory {
    override fun create(url: String, key: String): SupabaseClient {
        return createSupabaseClient(url, key) {
            install(Auth) {
                scheme = "com.aisleron"
                host = "auth-callback"
            }

            install(Postgrest)
        }
    }
}