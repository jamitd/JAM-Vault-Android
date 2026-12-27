package com.x8bit.bitwarden.data.billing.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.time.Instant

/**
 * What to tell a user whose plan has ended.
 */
sealed class PlanNotice : Parcelable {
    /**
     * Nothing in the user's own vault can be added or changed.
     */
    @Parcelize
    data object ViewOnly : PlanNotice()

    /**
     * The user's own vault works, but the items of these organizations cannot be changed.
     */
    @Parcelize
    data class OrganizationsViewOnly(
        val organizationNames: List<String>,
    ) : PlanNotice()

    /**
     * The plan has ended, but still works until the end of the last day.
     *
     * @property endedOn The last moment of the plan. Its day is a UTC date.
     * @property lastDay The last moment that the plan still works. Its day is a UTC date.
     */
    @Parcelize
    data class Grace(
        val endedOn: Instant,
        val lastDay: Instant,
    ) : PlanNotice()
}
