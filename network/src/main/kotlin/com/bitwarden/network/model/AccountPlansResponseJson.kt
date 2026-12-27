package com.bitwarden.network.model

import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant

/**
 * Response object returned when retrieving the plans that cover the current user.
 *
 * @property plans The user's own plan and the plans of their organizations.
 */
@Serializable
data class AccountPlansResponseJson(
    @SerialName("data")
    val plans: List<AccountPlanJson>,
) {

    /**
     * A plan that covers the current user.
     *
     * @property organizationId The organization that has the plan, or `null` for the user's own.
     * @property state Whether the plan still works.
     * @property isOwner Whether the plan is the user's own or belongs to an organization they own.
     * @property validUntil The moment the plan ends, or `null` when it has no end date or the user
     * does not own it.
     */
    @Serializable
    data class AccountPlanJson(
        @SerialName("organizationId")
        val organizationId: String?,

        @SerialName("state")
        val state: AccountPlanStateJson,

        @SerialName("isOwner")
        val isOwner: Boolean,

        @Contextual
        @SerialName("validUntil")
        val validUntil: Instant?,
    )
}
