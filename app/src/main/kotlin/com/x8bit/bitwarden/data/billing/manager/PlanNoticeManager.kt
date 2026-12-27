package com.x8bit.bitwarden.data.billing.manager

import com.x8bit.bitwarden.data.billing.model.PlanNotice
import kotlinx.coroutines.flow.Flow

/**
 * Works out whether the active user's vault is view-only, or soon will be, so that they know
 * before the server refuses a change.
 */
interface PlanNoticeManager {
    /**
     * Emits the notice to show, or `null` when every plan works, the notice was dismissed or the
     * plans cannot be retrieved. The plans are retrieved again for each new collector.
     */
    val planNoticeFlow: Flow<PlanNotice?>

    /**
     * Hides the given [planNotice] from the active user until the app restarts.
     */
    fun dismissPlanNotice(planNotice: PlanNotice)
}
