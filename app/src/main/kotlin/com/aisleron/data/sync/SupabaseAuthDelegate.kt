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

import android.content.Intent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.providers.Github
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow

interface SupabaseAuthDelegate {
    suspend fun signInWithEmail(client: SupabaseClient, email: String, password: String)
    suspend fun signInWithGithub(client: SupabaseClient)
    suspend fun signOut(client: SupabaseClient)
    fun getSessionStatusFlow(client: SupabaseClient): Flow<SessionStatus>
    suspend fun awaitInitialization(client: SupabaseClient)
    suspend fun handleAuthRedirect(client: SupabaseClient, platformPayload: Any)
}

class SupabaseAuthDelegateImpl : SupabaseAuthDelegate {
    override suspend fun signInWithEmail(client: SupabaseClient, email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signInWithGithub(client: SupabaseClient) {
        client.auth.signInWith(Github)
    }

    override suspend fun signOut(client: SupabaseClient) {
        client.auth.signOut()
    }

    override fun getSessionStatusFlow(client: SupabaseClient): Flow<SessionStatus> =
        client.auth.sessionStatus

    override suspend fun awaitInitialization(client: SupabaseClient) {
        client.auth.awaitInitialization()
    }

    override suspend fun handleAuthRedirect(client: SupabaseClient, platformPayload: Any) {
        (platformPayload as? Intent)?.let {
            client.handleDeeplinks(it)
        }
    }
}