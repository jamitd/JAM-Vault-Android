package com.x8bit.bitwarden.data.billing.manager

import app.cash.turbine.test
import com.bitwarden.core.data.util.asFailure
import com.bitwarden.core.data.util.asSuccess
import com.bitwarden.data.datasource.disk.model.EnvironmentUrlDataJson
import com.bitwarden.network.model.AccountPlanStateJson
import com.bitwarden.network.model.AccountPlansResponseJson
import com.bitwarden.network.model.KdfTypeJson
import com.bitwarden.network.model.SyncResponseJson
import com.bitwarden.network.model.createMockOrganizationNetwork
import com.bitwarden.network.service.BillingService
import com.x8bit.bitwarden.data.auth.datasource.disk.model.AccountJson
import com.x8bit.bitwarden.data.auth.datasource.disk.model.UserStateJson
import com.x8bit.bitwarden.data.auth.datasource.disk.util.FakeAuthDiskSource
import com.x8bit.bitwarden.data.billing.model.PlanNotice
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant

class PlanNoticeManagerTest {

    private val fakeAuthDiskSource = FakeAuthDiskSource().apply {
        userState = createUserState(activeUserId = USER_ID_1)
    }
    private val billingService: BillingService = mockk()

    private val planNoticeManager: PlanNoticeManager = PlanNoticeManagerImpl(
        authDiskSource = fakeAuthDiskSource,
        billingService = billingService,
    )

    @Test
    fun `planNoticeFlow should emit null without an active user`() = runTest {
        fakeAuthDiskSource.userState = null

        assertNull(planNoticeManager.planNoticeFlow.first())
        coVerify(exactly = 0) { billingService.getAccountPlans() }
    }

    @Test
    fun `planNoticeFlow should only emit null when the plans cannot be retrieved`() = runTest {
        coEvery { billingService.getAccountPlans() } returns Throwable("Fail!").asFailure()

        planNoticeManager.planNoticeFlow.test {
            assertNull(awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun `planNoticeFlow should only emit null when there are no plans`() = runTest {
        setup(plans = emptyList())

        assertNoNotice()
    }

    @Test
    fun `planNoticeFlow should only emit null when every plan works`() = runTest {
        setup(plans = listOf(createPlan(state = AccountPlanStateJson.ACTIVE)))

        assertNoNotice()
    }

    @Test
    fun `planNoticeFlow should emit ViewOnly when every plan is view-only`() = runTest {
        setup(
            plans = listOf(
                createPlan(state = AccountPlanStateJson.VIEW_ONLY),
                createPlan(state = AccountPlanStateJson.VIEW_ONLY, organizationId = "family"),
            ),
            organizations = listOf(createOrganization(id = "family")),
        )

        assertEquals(PlanNotice.ViewOnly, awaitNotice())
    }

    @Test
    fun `planNoticeFlow should name only the view-only organizations when another plan works`() =
        runTest {
            setup(
                plans = listOf(
                    createPlan(state = AccountPlanStateJson.ACTIVE),
                    createPlan(state = AccountPlanStateJson.VIEW_ONLY, organizationId = "work"),
                ),
                organizations = listOf(createOrganization(id = "work")),
            )

            assertEquals(
                PlanNotice.OrganizationsViewOnly(organizationNames = listOf("name-work")),
                awaitNotice(),
            )
        }

    @Suppress("MaxLineLength")
    @Test
    fun `planNoticeFlow should only emit null when an organization without a plan covers the user`() =
        runTest {
            setup(
                plans = listOf(createPlan(state = AccountPlanStateJson.VIEW_ONLY)),
                organizations = listOf(createOrganization(id = "licensed")),
            )

            assertNoNotice()
        }

    @Test
    fun `planNoticeFlow should ignore organizations that are turned off`() = runTest {
        setup(
            plans = listOf(createPlan(state = AccountPlanStateJson.VIEW_ONLY)),
            organizations = listOf(createOrganization(id = "off", isEnabled = false)),
        )

        assertEquals(PlanNotice.ViewOnly, awaitNotice())
    }

    @Test
    fun `planNoticeFlow should emit Grace with the last day to renew for the owner`() = runTest {
        setup(plans = listOf(createPlan(state = AccountPlanStateJson.GRACE)))

        assertEquals(
            PlanNotice.Grace(
                endedOn = Instant.parse("2027-02-28T23:59:59.999Z"),
                lastDay = Instant.parse("2027-03-14T23:59:59.999Z"),
            ),
            awaitNotice(),
        )
    }

    @Test
    fun `planNoticeFlow should only emit null in grace when another plan works`() = runTest {
        setup(
            plans = listOf(
                createPlan(state = AccountPlanStateJson.GRACE),
                createPlan(state = AccountPlanStateJson.ACTIVE, organizationId = "family"),
            ),
            organizations = listOf(createOrganization(id = "family")),
        )

        assertNoNotice()
    }

    @Test
    fun `planNoticeFlow should only emit null in grace when the user is not the owner`() = runTest {
        setup(
            plans = listOf(
                createPlan(
                    state = AccountPlanStateJson.GRACE,
                    organizationId = "family",
                    isOwner = false,
                ),
            ),
            organizations = listOf(createOrganization(id = "family")),
        )

        assertNoNotice()
    }

    @Test
    fun `dismissPlanNotice should hide the notice from the active user only`() = runTest {
        setup(plans = listOf(createPlan(state = AccountPlanStateJson.VIEW_ONLY)))

        planNoticeManager.planNoticeFlow.test {
            assertNull(awaitItem())
            assertEquals(PlanNotice.ViewOnly, awaitItem())

            planNoticeManager.dismissPlanNotice(planNotice = PlanNotice.ViewOnly)
            assertNull(awaitItem())

            fakeAuthDiskSource.userState = createUserState(activeUserId = USER_ID_2)
            assertEquals(PlanNotice.ViewOnly, awaitItem())
        }
    }

    private suspend fun awaitNotice(): PlanNotice? =
        planNoticeManager.planNoticeFlow.take(count = 2).toList().last()

    private suspend fun assertNoNotice() {
        planNoticeManager.planNoticeFlow.test {
            assertNull(awaitItem())
            expectNoEvents()
        }
        coVerify(exactly = 1) { billingService.getAccountPlans() }
    }

    private fun setup(
        plans: List<AccountPlansResponseJson.AccountPlanJson>,
        organizations: List<SyncResponseJson.Profile.Organization> = emptyList(),
    ) {
        coEvery {
            billingService.getAccountPlans()
        } returns AccountPlansResponseJson(plans = plans).asSuccess()
        fakeAuthDiskSource.storeOrganizations(userId = USER_ID_1, organizations = organizations)
    }
}

private const val USER_ID_1 = "2a135b23-e1fb-42c9-bec3-573857bc8181"
private const val USER_ID_2 = "b9d32ec0-6497-4582-9798-b350f53bfa02"

private fun createPlan(
    state: AccountPlanStateJson,
    organizationId: String? = null,
    isOwner: Boolean = true,
): AccountPlansResponseJson.AccountPlanJson = AccountPlansResponseJson.AccountPlanJson(
    organizationId = organizationId,
    state = state,
    isOwner = isOwner,
    validUntil = Instant.parse("2027-03-01T00:00:00Z").takeIf { isOwner },
)

private fun createOrganization(
    id: String,
    isEnabled: Boolean = true,
): SyncResponseJson.Profile.Organization =
    createMockOrganizationNetwork(number = 1, id = id, isEnabled = isEnabled)
        .copy(name = "name-$id")

private fun createUserState(activeUserId: String): UserStateJson = UserStateJson(
    activeUserId = activeUserId,
    accounts = mapOf(
        USER_ID_1 to createAccount(userId = USER_ID_1),
        USER_ID_2 to createAccount(userId = USER_ID_2),
    ),
)

private fun createAccount(userId: String): AccountJson = AccountJson(
    profile = AccountJson.Profile(
        userId = userId,
        email = "test@jamitd.co.uk",
        isEmailVerified = true,
        name = "JAM Vault Tester",
        hasPremiumPersonally = false,
        hasPremiumFromOrganization = null,
        stamp = null,
        organizationId = null,
        avatarColorHex = null,
        forcePasswordResetReason = null,
        kdfType = KdfTypeJson.ARGON2_ID,
        kdfIterations = 600000,
        kdfMemory = 16,
        kdfParallelism = 4,
        userDecryptionOptions = null,
        isTwoFactorEnabled = false,
        creationDate = Instant.parse("2024-09-13T01:00:00.00Z"),
        premiumTrialEndDate = null,
    ),
    settings = AccountJson.Settings(
        environmentUrlData = EnvironmentUrlDataJson.DEFAULT_US,
    ),
)
