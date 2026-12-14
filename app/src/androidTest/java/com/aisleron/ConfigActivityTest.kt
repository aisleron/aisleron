/*
 * Copyright (C) 2025-2026 aisleron.com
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

package com.aisleron

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry.getInstrumentation
import com.aisleron.di.KoinTestRule
import com.aisleron.di.generalTestModule
import com.aisleron.di.preferenceTestModule
import com.aisleron.di.syncTestModule
import com.aisleron.di.useCaseModule
import com.aisleron.di.viewModelTestModule
import com.aisleron.domain.sync.SyncSessionManager
import com.aisleron.testdata.data.sync.SyncSessionManagerTestImpl
import com.aisleron.ui.navigation.Destination
import com.aisleron.ui.navigation.IntentExtras.EXTRA_DESTINATION
import org.junit.Rule
import org.junit.Test
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue


class ConfigActivityTest : KoinTest {
    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    @get:Rule
    val koinTestRule = KoinTestRule(
        modules = listOf(
            viewModelTestModule, useCaseModule, preferenceTestModule, syncTestModule,
            generalTestModule
        )
    )

    @Test
    fun configActivity_NoBundleProvided_DefaultsToAboutScreen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, ConfigActivity::class.java)

        ActivityScenario.launch<ConfigActivity>(intent).use {
            val expectedText = context.getString(R.string.about_support_header)

            composeTestRule
                .onNodeWithText(expectedText)
                .assertIsDisplayed()
        }
    }

    @Test
    fun configActivity_AboutDestinationProvided_ShowsAboutScreen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, ConfigActivity::class.java).apply {
            putExtra(EXTRA_DESTINATION, Destination.About)
        }

        ActivityScenario.launch<ConfigActivity>(intent).use {
            val expectedText = context.getString(R.string.about_support_header)

            composeTestRule
                .onNodeWithText(expectedText)
                .assertIsDisplayed()
        }
    }

    @Test
    fun onCreate_HasAuthCallbackDeeplink_HandleCallback() {
        val context = getInstrumentation().targetContext
        val deepLinkUri = Uri.parse("com.aisleron://auth-callback?code=test_code")
        val launchIntent = Intent(context, ConfigActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = deepLinkUri
        }

        ActivityScenario.launch<ConfigActivity>(launchIntent).use { scenario ->
            scenario.onActivity {
                val sessionManager = get<SyncSessionManager>() as SyncSessionManagerTestImpl
                val actualIntent = sessionManager.platformPayload as? Intent
                assertEquals(Intent.ACTION_VIEW, actualIntent?.action)
                assertEquals(deepLinkUri, actualIntent?.data)
            }

            val expectedText = context.getString(R.string.account_sync)
            composeTestRule
                .onNodeWithText(expectedText)
                .assertIsDisplayed()
        }
    }

    @Test
    fun onCreate_IntentIsLaunchedFromHistory_SkipCallback() {
        val context = getInstrumentation().targetContext
        val deepLinkUri = Uri.parse("com.aisleron://auth-callback?code=test_code")
        val launchIntent = Intent(context, ConfigActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = deepLinkUri
            flags = Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY
        }

        ActivityScenario.launch<ConfigActivity>(launchIntent).use { scenario ->
            scenario.onActivity {
                val sessionManager = get<SyncSessionManager>() as SyncSessionManagerTestImpl
                assertNull(sessionManager.platformPayload)
            }

            val expectedText = context.getString(R.string.account_sync)
            composeTestRule
                .onNodeWithText(expectedText)
                .assertIsNotDisplayed()
        }
    }

    @Test
    fun onCreate_IntentHasNoData_SkipCallback() {
        val context = getInstrumentation().targetContext
        val launchIntent = Intent(context, ConfigActivity::class.java).apply {
            action = Intent.ACTION_VIEW
        }

        ActivityScenario.launch<ConfigActivity>(launchIntent).use { scenario ->
            scenario.onActivity {
                val sessionManager = get<SyncSessionManager>() as SyncSessionManagerTestImpl
                assertNull(sessionManager.platformPayload)
            }

            val expectedText = context.getString(R.string.account_sync)
            composeTestRule
                .onNodeWithText(expectedText)
                .assertIsNotDisplayed()
        }
    }

    @Test
    fun onCreate_NonAisleronIntent_SkipCallback() {
        val context = getInstrumentation().targetContext
        val deepLinkUri = Uri.parse("abc://def?code=test_code")
        val launchIntent = Intent(context, ConfigActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = deepLinkUri
        }

        ActivityScenario.launch<ConfigActivity>(launchIntent).use { scenario ->
            scenario.onActivity {
                val sessionManager = get<SyncSessionManager>() as SyncSessionManagerTestImpl
                assertNull(sessionManager.platformPayload)
            }

            val expectedText = context.getString(R.string.account_sync)
            composeTestRule
                .onNodeWithText(expectedText)
                .assertIsNotDisplayed()
        }
    }

    @Test
    fun onCreate_SavedInstanceStateNotNull_SkipsDuplicateCallback() {
        val context = getInstrumentation().targetContext
        val deepLinkUri = Uri.parse("com.aisleron://auth-callback?code=test_code")
        val launchIntent = Intent(context, ConfigActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = deepLinkUri
        }

        val sessionManager = get<SyncSessionManager>() as SyncSessionManagerTestImpl

        ActivityScenario.launch<ConfigActivity>(launchIntent).use { scenario ->
            scenario.onActivity {
                val initialPayload = sessionManager.platformPayload as? Intent
                assertNotNull(initialPayload)
            }

            sessionManager.resetPlatformPayload()
            scenario.recreate()

            scenario.onActivity {
                assertNull(sessionManager.platformPayload)
            }

            val expectedText = context.getString(R.string.account_sync)
            composeTestRule
                .onNodeWithText(expectedText)
                .assertIsDisplayed()
        }
    }

    @Test
    fun onNewIntent_AisleronCallback_ForwardsPayload() {
        val context = getInstrumentation().targetContext

        val initialIntent = Intent(context, ConfigActivity::class.java).apply {
            putExtra(EXTRA_DESTINATION, Destination.AccountPreferences)
        }

        val deepLinkUri = Uri.parse("com.aisleron://auth-callback?code=new_test_code")
        val newIntent = Intent(context, ConfigActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = deepLinkUri
            // addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }

        ActivityScenario.launch<ConfigActivity>(initialIntent).use { scenario ->
            scenario.onActivity { activity ->
                getInstrumentation().callActivityOnNewIntent(activity, newIntent)
            }

            //composeTestRule.waitForIdle()

            scenario.onActivity {
                val sessionManager = get<SyncSessionManager>() as SyncSessionManagerTestImpl
                val actualIntent = sessionManager.platformPayload as? Intent
                assertEquals(deepLinkUri, actualIntent?.data)
            }

            val expectedText = context.getString(R.string.account_sync)
            composeTestRule
                .onNodeWithText(expectedText)
                .assertIsDisplayed()

            assertTrue(true)
        }
    }
}