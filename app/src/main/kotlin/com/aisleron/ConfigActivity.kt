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

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.aisleron.ui.navigation.ConfigNavHost
import com.aisleron.ui.navigation.Destination
import com.aisleron.ui.navigation.IntentExtras.EXTRA_DESTINATION
import com.aisleron.ui.navigation.getDestinationExtra
import com.aisleron.ui.settings.DisplayPreferences
import com.aisleron.ui.theme.AisleronTheme
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class ConfigActivity : AppCompatActivity() {
    private val displayPreferences: DisplayPreferences by inject()

    private val viewModel: ConfigViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        super.onCreate(savedInstanceState)

        val isFreshAuthCallback = savedInstanceState == null && intent.isAuthCallback()

        if (isFreshAuthCallback) {
            handleDeepLink(intent)
        }

        val destination = resolveStartDestination(intent, isFreshAuthCallback)

        setContent {
            AisleronTheme(
                dynamicColor = displayPreferences.dynamicColor(),
                pureBlackStyle = displayPreferences.pureBlackStyle(),
                applicationTheme = displayPreferences.applicationTheme()
            ) {
                ConfigNavHost(
                    startDestination = destination
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLink(intent)
    }

    private fun resolveStartDestination(
        currentIntent: Intent?, isFreshAuthCallback: Boolean
    ): Destination {
        if (isFreshAuthCallback) {
            return Destination.AccountPreferences
        }

        return currentIntent?.getDestinationExtra(EXTRA_DESTINATION) ?: Destination.About
    }

    private fun handleDeepLink(currentIntent: Intent?) {
        if (currentIntent == null) return
        if (currentIntent.isAuthCallback()) {
            viewModel.handleAuthRedirect(currentIntent)
        }
    }

    private fun Intent?.isAuthCallback(): Boolean {
        if (this == null) return false
        if (action != Intent.ACTION_VIEW) return false
        if ((flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return false
        val data = data ?: return false
        return data.scheme == "com.aisleron" && data.host == "auth-callback"
    }
}