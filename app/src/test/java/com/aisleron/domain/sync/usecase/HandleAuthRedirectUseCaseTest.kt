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

package com.aisleron.domain.sync.usecase

import com.aisleron.domain.base.AisleronException
import com.aisleron.domain.sync.SyncSessionStatus
import com.aisleron.testdata.data.sync.SyncSessionManagerTestImpl
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertInstanceOf

class HandleAuthRedirectUseCaseTest {
    private lateinit var sessionManager: SyncSessionManagerTestImpl
    private lateinit var handleAuthRedirectUseCase: HandleAuthRedirectUseCase

    @BeforeEach
    fun setUp() {
        sessionManager = SyncSessionManagerTestImpl(SyncSessionStatus.NotConfigured)
        handleAuthRedirectUseCase = HandleAuthRedirectUseCase(sessionManager)
    }

    @Test
    fun invoke_CallsSessionManage() = runTest {
        val payload = "Sample String"

        handleAuthRedirectUseCase(payload)

        val resultPayload = sessionManager.platformPayload as? String
        assertEquals(payload, resultPayload)
    }

    @Test
    fun invoke_SuccessfulRedirect_ReturnSuccess() = runTest {
        val payload = "Sample String"

        val result = handleAuthRedirectUseCase(payload)

        assertTrue(result.isSuccess)
    }

    @Test
    fun invoke_FailedRedirect_ReturnFailure() = runTest {
        val errorMsg = "Auth Exception"
        sessionManager.failWith(Exception(errorMsg))
        val payload = "Sample String"

        val result = handleAuthRedirectUseCase(payload)

        assertTrue(result.isFailure)

        val exception = result.exceptionOrNull()
        assertInstanceOf<AisleronException.AuthException>(exception)
        assertEquals(errorMsg, exception.cause?.message)
    }
}