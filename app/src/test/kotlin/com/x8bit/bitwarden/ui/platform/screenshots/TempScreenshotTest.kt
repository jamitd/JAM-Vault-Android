package com.x8bit.bitwarden.ui.platform.screenshots

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import com.bitwarden.core.data.repository.util.bufferedMutableSharedFlow
import com.bitwarden.data.repository.model.Environment
import com.bitwarden.ui.platform.components.account.model.AccountSummary
import com.bitwarden.ui.platform.feature.settings.appearance.model.AppTheme
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.util.asText
import com.x8bit.bitwarden.ui.auth.feature.landing.LandingEvent
import com.x8bit.bitwarden.ui.auth.feature.landing.LandingScreen
import com.x8bit.bitwarden.ui.auth.feature.landing.LandingState
import com.x8bit.bitwarden.ui.auth.feature.landing.LandingViewModel
import com.x8bit.bitwarden.ui.auth.feature.vaultunlock.VaultUnlockEvent
import com.x8bit.bitwarden.ui.auth.feature.vaultunlock.VaultUnlockScreen
import com.x8bit.bitwarden.ui.auth.feature.vaultunlock.VaultUnlockState
import com.x8bit.bitwarden.ui.auth.feature.vaultunlock.VaultUnlockViewModel
import com.x8bit.bitwarden.data.auth.repository.model.VaultUnlockType
import com.x8bit.bitwarden.ui.platform.base.BitwardenComposeTest
import com.x8bit.bitwarden.ui.platform.feature.settings.about.AboutEvent
import com.x8bit.bitwarden.ui.platform.feature.settings.about.AboutScreen
import com.x8bit.bitwarden.ui.platform.feature.settings.about.AboutState
import com.x8bit.bitwarden.ui.platform.feature.settings.about.AboutViewModel
import com.x8bit.bitwarden.ui.platform.model.FeatureFlagsState
import com.x8bit.bitwarden.ui.vault.feature.vault.VaultEvent
import com.x8bit.bitwarden.ui.vault.feature.vault.VaultScreen
import com.x8bit.bitwarden.ui.vault.feature.vault.VaultState
import com.x8bit.bitwarden.ui.vault.feature.vault.VaultViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h860dp-xhdpi")
class TempScreenshotTest : BitwardenComposeTest() {
    init {
        System.setProperty("robolectric.pixelCopyRenderMode", "hardware")
    }

    private fun save(name: String) {
        composeTestRule.waitForIdle()
        val bitmap = composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        val file = File("build/screenshots/$name.png").apply { parentFile?.mkdirs() }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun landingLight() = landing(AppTheme.LIGHT, "1-start-light")

    @Test
    fun landingDark() = landing(AppTheme.DARK, "1-start-dark")

    @Test
    fun unlockLight() = unlock(AppTheme.LIGHT, "2-unlock-light")

    @Test
    fun vaultLight() = vault(AppTheme.LIGHT, "3-vault-light")

    @Test
    fun vaultDark() = vault(AppTheme.DARK, "3-vault-dark")

    @Test
    fun aboutLight() {
        val vm = mockk<AboutViewModel>(relaxed = true) {
            every { eventFlow } returns bufferedMutableSharedFlow<AboutEvent>()
            every { stateFlow } returns MutableStateFlow(
                AboutState(
                    version = "Version: 2026.12.0".asText(),
                    sdkVersion = "SDK: 4.0.0".asText(),
                    serverData = "Server: vault.jamitd.co.uk".asText(),
                    deviceData = "".asText(),
                    ciData = "".asText(),
                    isSubmitCrashLogsEnabled = false,
                    shouldShowCrashLogsButton = false,
                    isFlightRecorderEnabled = false,
                    flightRecorderSubtext = null,
                    copyrightInfo = (
                        "© JAM IT & Design 2026\n" +
                            "Based on Bitwarden, © Bitwarden Inc. 2015-2026"
                        ).asText(),
                ),
            )
        }
        setContent(theme = AppTheme.LIGHT) {
            AboutScreen(
                viewModel = vm,
                onNavigateBack = {},
                onNavigateToFlightRecorder = {},
                onNavigateToRecordedLogs = {},
            )
        }
        save("4-about-light")
    }

    private fun landing(theme: AppTheme, name: String) {
        val vm = mockk<LandingViewModel>(relaxed = true) {
            every { eventFlow } returns bufferedMutableSharedFlow<LandingEvent>()
            every { stateFlow } returns MutableStateFlow(
                LandingState(
                    emailInput = "alex@example.com",
                    isContinueButtonEnabled = true,
                    isRememberEmailEnabled = true,
                    selectedEnvironmentType = Environment.Type.US,
                    selectedEnvironmentLabel = Environment.Prod.Us.label,
                    isSelectedEnvironmentFedRamp = false,
                    dialog = null,
                    accountSummaries = persistentListOf(),
                    isFedRampEnabled = false,
                    disableCreateAccount = false,
                ),
            )
        }
        setContent(theme = theme) {
            LandingScreen(
                onNavigateToLogin = {},
                onNavigateToEnvironment = {},
                onNavigateToStartRegistration = {},
                onNavigateToPreAuthSettings = {},
                viewModel = vm,
            )
        }
        save(name)
    }

    private fun unlock(theme: AppTheme, name: String) {
        val vm = mockk<VaultUnlockViewModel>(relaxed = true) {
            every { eventFlow } returns bufferedMutableSharedFlow<VaultUnlockEvent>()
            every { stateFlow } returns MutableStateFlow(
                VaultUnlockState(
                    accountSummaries = persistentListOf(ACCOUNT),
                    avatarColorString = "#57194B",
                    dialog = null,
                    email = ACCOUNT.email,
                    environmentUrl = "vault.jamitd.co.uk",
                    hideInput = false,
                    initials = "AS",
                    input = "",
                    isBiometricsValid = true,
                    isBiometricEnabled = true,
                    showAccountMenu = true,
                    showBiometricInvalidatedMessage = false,
                    userId = ACCOUNT.userId,
                    vaultUnlockType = VaultUnlockType.MASTER_PASSWORD,
                    hasMasterPassword = true,
                    isFromLockFlow = false,
                ),
            )
        }
        setContent(
            theme = theme,
            biometricsManager = mockk(relaxed = true) {
                every { isBiometricsSupported } returns true
            },
        ) {
            VaultUnlockScreen(viewModel = vm)
        }
        save(name)
    }

    @Suppress("LongMethod")
    private fun vault(theme: AppTheme, name: String) {
        val vm = mockk<VaultViewModel>(relaxed = true) {
            every { eventFlow } returns bufferedMutableSharedFlow<VaultEvent>()
            every { stateFlow } returns MutableStateFlow(
                VaultState(
                    appBarTitle = BitwardenString.my_vault.asText(),
                    avatarColorString = "#57194B",
                    initials = "AS",
                    accountSummaries = persistentListOf(ACCOUNT),
                    viewState = CONTENT,
                    isPremium = true,
                    isPullToRefreshSettingEnabled = false,
                    baseIconUrl = "",
                    isIconLoadingDisabled = true,
                    hasMasterPassword = true,
                    isRefreshing = false,
                    showImportActionCard = false,
                    flightRecorderSnackBar = null,
                    cipherDecryptionFailureIds = persistentListOf(),
                    hasShownDecryptionFailureAlert = false,
                    restrictItemTypesPolicyOrgIds = emptyList(),
                    isIntroducingArchiveActionCardDismissed = true,
                    validTotpIds = persistentSetOf(),
                    policyBanner = null,
                ),
            )
        }
        setContent(
            theme = theme,
            intentManager = mockk(relaxed = true),
            appReviewManager = mockk(relaxed = true),
            featureFlagsState = FeatureFlagsState(isVfo1FoundationEnabled = true),
        ) {
            VaultScreen(
                viewModel = vm,
                onNavigateToVaultAddItemScreen = {},
                onNavigateToVaultItemScreen = {},
                onNavigateToVaultEditItemScreen = {},
                onNavigateToVaultItemListingScreen = {},
                onDimBottomNavBarRequest = {},
                onNavigateToVerificationCodeScreen = {},
                onNavigateToSearchVault = {},
                onNavigateToImportLogins = {},
                onNavigateToSetupAutofill = {},
                onNavigateToSetupBrowserAutofill = {},
                onNavigateToAddFolderScreen = {},
                onNavigateToAboutScreen = {},
                onNavigateToAutofillScreen = {},
                onNavigateToPlan = {},
            )
        }
        save(name)
    }
}

private val ACCOUNT = AccountSummary(
    userId = "user",
    name = "Alex Smith",
    email = "alex@example.com",
    avatarColorHex = "#57194B",
    environmentLabel = "vault.jamitd.co.uk",
    isActive = true,
    isLoggedIn = true,
    isVaultUnlocked = true,
)

private fun login(id: String, name: String, user: String) = VaultState.ViewState.VaultItem.Login(
    id = id,
    name = name.asText(),
    username = user.asText(),
    overflowOptions = persistentListOf(),
    shouldShowMasterPasswordReprompt = false,
    hasDecryptionError = false,
)

private val CONTENT = VaultState.ViewState.Content(
    loginItemsCount = 24,
    cardItemsCount = 2,
    identityItemsCount = 1,
    secureNoteItemsCount = 5,
    favoriteItems = listOf(
        login("1", "Office email", "alex@example.com"),
        login("2", "Online banking", "alexsmith"),
    ),
    folderItems = listOf(
        VaultState.ViewState.FolderItem(id = "f", name = "Work".asText(), itemCount = 12),
    ),
    noFolderItems = emptyList(),
    collectionItems = emptyList(),
    trashItemsCount = 0,
    totpItemsCount = 3,
    itemTypesCount = 4,
    sshKeyItemsCount = 0,
    bankAccountItemsCount = 0,
    licenseItemsCount = 0,
    passportItemsCount = 0,
    archivedItemsCount = 0,
    archiveSubText = null,
    archiveEndIcon = null,
    showCardGroup = true,
    showBankAccountGroup = false,
    showLicenseGroup = false,
    showPassportGroup = false,
)
