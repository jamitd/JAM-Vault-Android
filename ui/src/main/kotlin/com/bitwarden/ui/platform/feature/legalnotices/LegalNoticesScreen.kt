package com.bitwarden.ui.platform.feature.legalnotices

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.bitwarden.ui.R
import com.bitwarden.ui.platform.base.util.mirrorIfRtl
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.components.appbar.BitwardenTopAppBar
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.components.row.BitwardenTextRow
import com.bitwarden.ui.platform.components.scaffold.BitwardenScaffold
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.composition.LocalClock
import com.bitwarden.ui.platform.composition.LocalIntentManager
import com.bitwarden.ui.platform.manager.IntentManager
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import java.time.Clock
import java.time.Year

private const val APP_SOURCE_URL = "https://github.com/jamitd/JAM-Vault-Android"
private const val SERVER_SOURCE_URL = "https://github.com/jamitd/JAM-Vault-Server"

/**
 * Displays the "Appropriate Legal Notices" that section 5(d) of the GPL v3.0 asks for: the
 * copyright notices, the lack of warranty, the right to pass the app on under the license, and
 * the text of the license. It also says where to get the source code.
 *
 * Bitwarden's copyright notice must stay on this screen.
 */
@Composable
fun LegalNoticesScreen(
    onNavigateBack: () -> Unit,
    intentManager: IntentManager = LocalIntentManager.current,
    clock: Clock = LocalClock.current,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    BitwardenScaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            BitwardenTopAppBar(
                title = stringResource(id = BitwardenString.legal_notices),
                scrollBehavior = scrollBehavior,
                navigationIcon = rememberVectorPainter(id = BitwardenDrawable.ic_back),
                navigationIconContentDescription = stringResource(id = BitwardenString.back),
                onNavigationIconClick = onNavigateBack,
            )
        },
    ) {
        LegalNoticesContent(
            year = Year.now(clock).value,
            onLinkClick = { intentManager.launchUri(it.toUri()) },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun LegalNoticesContent(
    year: Int,
    onLinkClick: (url: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isLicenseShown by rememberSaveable { mutableStateOf(value = false) }
    Column(modifier = modifier.verticalScroll(state = rememberScrollState())) {
        Spacer(modifier = Modifier.height(height = 12.dp))
        Notice(
            text = "© 2015-$year Bitwarden Inc.\nModifications © $year JAM IT & Design Ltd",
        )
        Notice(text = stringResource(id = BitwardenString.jam_vault_is_a_modified_version))
        Notice(text = stringResource(id = BitwardenString.this_software_comes_with_no_warranty))
        Notice(text = stringResource(id = BitwardenString.you_can_copy_change_and_share))
        Notice(text = stringResource(id = BitwardenString.you_can_get_the_source_code))
        BitwardenTextRow(
            text = stringResource(id = BitwardenString.read_the_gnu_general_public_license),
            onClick = { isLicenseShown = !isLicenseShown },
            cardStyle = CardStyle.Full,
            modifier = Modifier
                .testTag(tag = "ReadLicenseRow")
                .standardHorizontalMargin()
                .fillMaxWidth(),
        ) {
            Icon(
                painter = rememberVectorPainter(id = BitwardenDrawable.ic_chevron_down),
                contentDescription = null,
                tint = BitwardenTheme.colorScheme.icon.primary,
                modifier = Modifier.rotate(degrees = if (isLicenseShown) 180f else 0f),
            )
        }
        Spacer(modifier = Modifier.height(height = 16.dp))
        if (isLicenseShown) {
            Notice(
                text = rememberLicenseText(),
                modifier = Modifier.testTag(tag = "LicenseText"),
            )
        }
        LinkRow(
            text = stringResource(id = BitwardenString.source_code_for_this_app),
            onClick = { onLinkClick(APP_SOURCE_URL) },
            cardStyle = CardStyle.Top(),
            modifier = Modifier.testTag(tag = "AppSourceCodeRow"),
        )
        LinkRow(
            text = stringResource(id = BitwardenString.source_code_for_the_server),
            onClick = { onLinkClick(SERVER_SOURCE_URL) },
            cardStyle = CardStyle.Bottom,
            modifier = Modifier.testTag(tag = "ServerSourceCodeRow"),
        )
        Spacer(modifier = Modifier.height(height = 16.dp))
        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}

@Composable
private fun rememberLicenseText(): String {
    val resources = LocalResources.current
    return remember(resources) {
        resources.openRawResource(R.raw.gpl_3_0).bufferedReader().use { it.readText() }
    }
}

@Composable
private fun Notice(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = BitwardenTheme.typography.bodyMedium,
        color = BitwardenTheme.colorScheme.text.primary,
        modifier = modifier
            .standardHorizontalMargin()
            .fillMaxWidth()
            .padding(bottom = 16.dp),
    )
}

@Composable
private fun LinkRow(
    text: String,
    onClick: () -> Unit,
    cardStyle: CardStyle,
    modifier: Modifier = Modifier,
) {
    BitwardenTextRow(
        text = text,
        onClick = onClick,
        cardStyle = cardStyle,
        modifier = modifier
            .standardHorizontalMargin()
            .fillMaxWidth(),
    ) {
        Icon(
            painter = rememberVectorPainter(id = BitwardenDrawable.ic_external_link),
            contentDescription = stringResource(id = BitwardenString.external_link),
            tint = BitwardenTheme.colorScheme.icon.primary,
            modifier = Modifier.mirrorIfRtl(),
        )
    }
}
