package com.bitwarden.authenticator.ui.screenshots

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import com.bitwarden.authenticator.ui.authenticator.feature.itemlisting.ItemListingEvent
import com.bitwarden.authenticator.ui.authenticator.feature.itemlisting.ItemListingScreen
import com.bitwarden.authenticator.ui.authenticator.feature.itemlisting.ItemListingState
import com.bitwarden.authenticator.ui.authenticator.feature.itemlisting.ItemListingViewModel
import com.bitwarden.authenticator.ui.platform.base.AuthenticatorComposeTest
import com.bitwarden.authenticator.ui.platform.components.listitem.model.SharedCodesDisplayState
import com.bitwarden.authenticator.ui.platform.components.listitem.model.VerificationCodeDisplayItem
import com.bitwarden.authenticator.ui.platform.manager.permissions.FakePermissionManager
import com.bitwarden.core.data.repository.util.bufferedMutableSharedFlow
import com.bitwarden.ui.platform.feature.settings.appearance.model.AppTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h860dp-xhdpi")
class TempScreenshotTest : AuthenticatorComposeTest() {
    init {
        System.setProperty("robolectric.pixelCopyRenderMode", "hardware")
    }

    @Test
    fun codes() {
        val vm = mockk<ItemListingViewModel>(relaxed = true) {
            every { eventFlow } returns bufferedMutableSharedFlow<ItemListingEvent>()
            every { stateFlow } returns MutableStateFlow(
                ItemListingState(
                    alertThresholdSeconds = 7,
                    isShowNextCodeEnabled = false,
                    viewState = ItemListingState.ViewState.Content(
                        actionCard = null,
                        favoriteItems = persistentListOf(
                            code("1", "Office email", "482913", 21, true),
                        ),
                        itemList = persistentListOf(
                            code("2", "Online banking", "730254", 21, false),
                            code("3", "Web hosting", "195867", 5, false),
                        ),
                        sharedItems = SharedCodesDisplayState.Codes(persistentListOf()),
                    ),
                    dialog = null,
                ),
            )
        }
        setContent(
            theme = AppTheme.LIGHT,
            intentManager = mockk(relaxed = true),
            permissionsManager = FakePermissionManager(),
        ) {
            ItemListingScreen(
                viewModel = vm,
                onNavigateBack = {},
                onNavigateToSearch = {},
                onNavigateToQrCodeScanner = {},
                onNavigateToManualKeyEntry = {},
                onNavigateToEditItemScreen = {},
            )
        }
        composeTestRule.waitForIdle()
        val bitmap = composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        val file = File("build/screenshots/5-authenticator-light.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun code(id: String, title: String, code: String, left: Int, favorite: Boolean) =
        VerificationCodeDisplayItem(
            id = id,
            title = title,
            subtitle = "alex@example.com",
            timeLeftSeconds = left,
            periodSeconds = 30,
            alertThresholdSeconds = 7,
            authCode = code,
            favorite = favorite,
            showOverflow = true,
            showMoveToBitwarden = false,
        )
}
