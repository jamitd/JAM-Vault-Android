package com.x8bit.bitwarden.data.platform.util

import com.bitwarden.data.datasource.disk.model.EnvironmentUrlDataJson
import com.bitwarden.data.repository.model.Environment
import com.bitwarden.ui.platform.manager.intent.model.AuthTabData

/**
 * Creates the appropriate Duo [AuthTabData] for the given [EnvironmentUrlDataJson].
 */
val Environment.duoAuthTabData: AuthTabData get() = authTabData(kind = "duo")

/**
 * Creates the appropriate WebAuthn [AuthTabData] for the given [EnvironmentUrlDataJson].
 */
val Environment.webAuthnAuthTabData: AuthTabData get() = authTabData(kind = "webauthn")

/**
 * Creates the appropriate SSO [AuthTabData] for the given [EnvironmentUrlDataJson].
 */
val Environment.ssoAuthTabData: AuthTabData get() = authTabData(kind = "sso")

private fun Environment.authTabData(
    kind: String,
): AuthTabData = when (this) {
    is Environment.Prod.Us -> {
        // JAM Vault runs on one self-hosted style server, so callbacks use the app's own scheme.
        AuthTabData.CustomScheme(
            callbackUrl = "jamvault://$kind-callback",
        )
    }

    is Environment.Prod.Eu -> {
        AuthTabData.HttpsScheme(
            host = "bitwarden.eu",
            path = "$kind-callback",
        )
    }

    is Environment.Prod.FedRamp -> {
        AuthTabData.HttpsScheme(
            host = "bitwarden-gov.com",
            path = "$kind-callback",
        )
    }

    is Environment.SelfHosted -> {
        if (this.isInternal) {
            AuthTabData.HttpsScheme(
                host = "bitwarden.pw",
                path = "$kind-callback",
            )
        } else {
            AuthTabData.CustomScheme(
                callbackUrl = "jamvault://$kind-callback",
            )
        }
    }
}

/**
 * Returns the deeplink scheme name sent to the server.
 *
 * The server only recognizes "bitwarden" and "https". It answers "bitwarden" by redirecting to the
 * app's own `jamvault://` scheme, so this value must stay as it is.
 */
val Environment.appLinksScheme: String
    get() = when (this) {
        is Environment.Prod.Us -> "bitwarden"
        is Environment.Prod.Eu,
        is Environment.Prod.FedRamp,
            -> "https"

        is Environment.SelfHosted -> if (this.isInternal) "https" else "bitwarden"
    }
