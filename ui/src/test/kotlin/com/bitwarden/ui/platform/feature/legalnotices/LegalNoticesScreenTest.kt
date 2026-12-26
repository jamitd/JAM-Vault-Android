package com.bitwarden.ui.platform.feature.legalnotices

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.net.toUri
import com.bitwarden.ui.platform.base.BaseComposeTest
import com.bitwarden.ui.platform.manager.IntentManager
import com.bitwarden.ui.platform.theme.BitwardenTheme
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class LegalNoticesScreenTest : BaseComposeTest() {
    private var haveCalledNavigateBack = false
    private val intentManager: IntentManager = mockk {
        every { launchUri(any()) } just runs
    }

    @Before
    fun setup() {
        setTestContent {
            BitwardenTheme {
                LegalNoticesScreen(
                    onNavigateBack = { haveCalledNavigateBack = true },
                    intentManager = intentManager,
                    clock = Clock.fixed(Instant.parse("2027-01-15T12:00:00Z"), ZoneOffset.UTC),
                )
            }
        }
    }

    @Test
    fun `both copyright notices and the warranty statement should be displayed`() {
        composeTestRule
            .onNodeWithText(
                text = "© 2015-2027 Bitwarden Inc.\nModifications © 2027 JAM IT & Design Ltd",
            )
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText(text = "no warranty", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun `link rows should open the source code`() {
        mapOf(
            "Source code for this app" to "https://github.com/jamitd/JAM-Vault-Android",
            "Source code for the server" to "https://github.com/jamitd/JAM-Vault-Server",
        ).forEach { (label, url) ->
            composeTestRule.onNodeWithText(text = label).performScrollTo().performClick()
            verify(exactly = 1) { intentManager.launchUri(url.toUri()) }
        }
    }

    @Test
    fun `license row should show and hide the full license text`() {
        val licenseRow = composeTestRule
            .onNodeWithText(text = "Read the GNU General Public License")
        val licenseText = composeTestRule
            .onNodeWithText(text = "END OF TERMS AND CONDITIONS", substring = true)
        licenseText.assertDoesNotExist()

        licenseRow.performScrollTo().performClick()
        licenseText.assertExists()

        licenseRow.performScrollTo().performClick()
        licenseText.assertDoesNotExist()
    }

    @Test
    fun `back click should call onNavigateBack`() {
        composeTestRule.onNodeWithContentDescription(label = "Back").performClick()
        assertTrue(haveCalledNavigateBack)
    }
}
