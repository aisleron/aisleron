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

package com.aisleron.domain.sync

import kotlinx.coroutines.flow.Flow

interface SyncSessionManager {
    val sessionStatus: Flow<SyncSessionStatus>
    suspend fun signInWithEmail(email: String, password: String): Result<Unit>
    suspend fun signInWithGithub(): Result<Unit>
    suspend fun signOut(): Result<Unit>
    fun refreshStatus()
    suspend fun handleAuthRedirect(platformPayload: Any): Result<Unit>
}