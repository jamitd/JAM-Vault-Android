package com.bitwarden.network.model

import androidx.annotation.Keep
import com.bitwarden.core.data.serializer.BaseEnumeratedIntSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents whether an account plan still works.
 */
@Serializable(AccountPlanStateSerializer::class)
enum class AccountPlanStateJson {
    /**
     * The plan works.
     */
    @SerialName("0")
    ACTIVE,

    /**
     * The plan has ended, but still works for a short time.
     */
    @SerialName("1")
    GRACE,

    /**
     * Items can be viewed and exported, but not added or changed.
     */
    @SerialName("2")
    VIEW_ONLY,
}

@Keep
private class AccountPlanStateSerializer : BaseEnumeratedIntSerializer<AccountPlanStateJson>(
    className = "AccountPlanStateJson",
    values = AccountPlanStateJson.entries.toTypedArray(),
)
