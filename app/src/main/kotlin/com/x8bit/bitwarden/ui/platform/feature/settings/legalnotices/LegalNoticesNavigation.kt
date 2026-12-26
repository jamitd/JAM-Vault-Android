package com.x8bit.bitwarden.ui.platform.feature.settings.legalnotices

import androidx.navigation3.runtime.EntryProviderScope
import com.bitwarden.ui.platform.feature.legalnotices.LegalNoticesScreen
import com.bitwarden.ui.platform.navigation.NavigationController
import com.bitwarden.ui.platform.navigation.util.pushEntry
import com.x8bit.bitwarden.ui.auth.feature.auth.AuthGraph
import com.x8bit.bitwarden.ui.platform.feature.settings.PreAuthSettingsGraph
import com.x8bit.bitwarden.ui.platform.feature.settings.SettingsGraph

/**
 * Add the legal notices screen to the settings navigation entries.
 */
fun EntryProviderScope<SettingsGraph>.legalNoticesDestination(
    onNavigateBack: () -> Unit,
) {
    pushEntry<SettingsGraph.LegalNoticesRoute> {
        LegalNoticesScreen(onNavigateBack = onNavigateBack)
    }
}

/**
 * Add the legal notices screen to the pre-authentication settings navigation entries.
 */
fun EntryProviderScope<PreAuthSettingsGraph>.preAuthLegalNoticesDestination(
    onNavigateBack: () -> Unit,
) {
    pushEntry<PreAuthSettingsGraph.LegalNoticesRoute> {
        LegalNoticesScreen(onNavigateBack = onNavigateBack)
    }
}

/**
 * Add the legal notices screen to the auth navigation entries.
 */
fun EntryProviderScope<AuthGraph>.authLegalNoticesDestination(
    onNavigateBack: () -> Unit,
) {
    pushEntry<AuthGraph.LegalNoticesRoute> {
        LegalNoticesScreen(onNavigateBack = onNavigateBack)
    }
}

/**
 * Navigate to the legal notices screen.
 */
fun NavigationController<SettingsGraph>.navigateToLegalNotices() {
    this.navigate(route = SettingsGraph.LegalNoticesRoute)
}

/**
 * Navigate to the pre-authentication legal notices screen.
 */
fun NavigationController<PreAuthSettingsGraph>.navigateToPreAuthLegalNotices() {
    this.navigate(route = PreAuthSettingsGraph.LegalNoticesRoute)
}

/**
 * Navigate to the legal notices screen from the landing screen.
 */
fun NavigationController<AuthGraph>.navigateToAuthLegalNotices() {
    this.navigate(route = AuthGraph.LegalNoticesRoute)
}
