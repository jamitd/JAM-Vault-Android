package com.x8bit.bitwarden.data.billing.manager

import com.bitwarden.network.model.AccountPlanStateJson
import com.bitwarden.network.model.AccountPlansResponseJson
import com.bitwarden.network.model.SyncResponseJson
import com.bitwarden.network.service.BillingService
import com.x8bit.bitwarden.data.auth.datasource.disk.AuthDiskSource
import com.x8bit.bitwarden.data.auth.repository.util.activeUserIdChangesFlow
import com.x8bit.bitwarden.data.billing.model.PlanNotice
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import java.time.Duration

/**
 * How long an ended plan keeps working. Matches the server.
 */
private const val GRACE_DAYS: Long = 14L

/**
 * The default implementation of the [PlanNoticeManager].
 */
class PlanNoticeManagerImpl(
    private val authDiskSource: AuthDiskSource,
    private val billingService: BillingService,
) : PlanNoticeManager {
    private val mutableDismissedNoticesFlow =
        MutableStateFlow<Set<Pair<String, PlanNotice>>>(emptySet())

    @OptIn(ExperimentalCoroutinesApi::class)
    override val planNoticeFlow: Flow<PlanNotice?> = authDiskSource
        .activeUserIdChangesFlow
        .flatMapLatest { userId -> userId?.let(::userPlanNoticeFlow) ?: flowOf(null) }
        .distinctUntilChanged()

    override fun dismissPlanNotice(planNotice: PlanNotice) {
        val userId = authDiskSource.userState?.activeUserId ?: return
        mutableDismissedNoticesFlow.update { it + (userId to planNotice) }
    }

    private fun userPlanNoticeFlow(userId: String): Flow<PlanNotice?> = flow {
        emit(null)
        val plans = billingService
            .getAccountPlans()
            .getOrNull()
            ?.plans
            ?: return@flow
        emitAll(
            combine(
                authDiskSource.getOrganizationsFlow(userId = userId),
                mutableDismissedNoticesFlow,
            ) { organizations, dismissedNotices ->
                plans
                    .toPlanNotice(organizations = organizations.orEmpty().filter { it.isEnabled })
                    ?.takeUnless { (userId to it) in dismissedNotices }
            },
        )
    }
}

private fun List<AccountPlansResponseJson.AccountPlanJson>.toPlanNotice(
    organizations: List<SyncResponseJson.Profile.Organization>,
): PlanNotice? {
    if (this.all { it.state == AccountPlanStateJson.ACTIVE }) return null

    // An organization without a plan record is not in the list, and is never view-only.
    val isEveryOrganizationListed = organizations.all { organization ->
        this.any { it.organizationId == organization.id }
    }
    if (isEveryOrganizationListed) {
        if (this.all { it.state == AccountPlanStateJson.VIEW_ONLY }) return PlanNotice.ViewOnly
        this.toGraceNotice()?.let { return it }
    }

    return organizations
        .filter { organization ->
            this.any {
                it.organizationId == organization.id && it.state == AccountPlanStateJson.VIEW_ONLY
            }
        }
        .mapNotNull { it.name }
        .takeIf { it.isNotEmpty() }
        ?.let { PlanNotice.OrganizationsViewOnly(organizationNames = it) }
}

/**
 * Returns the notice for a plan that has ended but still works, when the user owns that plan and
 * no other plan covers them.
 */
private fun List<AccountPlansResponseJson.AccountPlanJson>.toGraceNotice(): PlanNotice.Grace? {
    if (this.any { it.state == AccountPlanStateJson.ACTIVE }) return null
    return this
        .firstOrNull { it.isOwner && it.state == AccountPlanStateJson.GRACE }
        ?.validUntil
        // The stored moment is the start of the day after the plan's last day.
        ?.minusMillis(1L)
        ?.let {
            PlanNotice.Grace(
                endedOn = it,
                lastDay = it.plus(Duration.ofDays(GRACE_DAYS)),
            )
        }
}
