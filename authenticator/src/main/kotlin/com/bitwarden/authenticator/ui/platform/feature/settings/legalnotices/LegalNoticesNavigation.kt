package com.bitwarden.authenticator.ui.platform.feature.settings.legalnotices

import androidx.navigation3.runtime.EntryProviderScope
import com.bitwarden.authenticator.ui.platform.feature.settings.SettingsGraph
import com.bitwarden.ui.platform.feature.legalnotices.LegalNoticesScreen
import com.bitwarden.ui.platform.navigation.NavigationController
import com.bitwarden.ui.platform.navigation.util.pushEntry

/**
 * Add the legal notices destination to the navigation entries.
 */
fun EntryProviderScope<SettingsGraph>.legalNoticesDestination(
    onNavigateBack: () -> Unit,
) {
    pushEntry<SettingsGraph.LegalNoticesRoute> {
        LegalNoticesScreen(onNavigateBack = onNavigateBack)
    }
}

/**
 * Navigate to the legal notices screen.
 */
fun NavigationController<SettingsGraph>.navigateToLegalNotices() {
    this.navigate(route = SettingsGraph.LegalNoticesRoute)
}
