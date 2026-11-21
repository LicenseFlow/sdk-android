package dev.licenseflow

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Canonical REST paths (SDK v2.3+). The api.licenseflow.dev gateway serves
 * both these and the legacy paths (/v1/<name>, /functions/v1/<name>) indefinitely.
 */
class CanonicalEndpoints : Interceptor {
    companion object {
        val PATHS: Map<String, String> = mapOf(
            "verify-license" to "/v1/licenses/verify",
            "activate-license" to "/v1/licenses/activate",
            "deactivate-license" to "/v1/licenses/deactivate",
            "checkout-license" to "/v1/licenses/checkout",
            "checkin-license" to "/v1/licenses/checkin",
            "lease-status" to "/v1/licenses/lease-status",
            "generate-offline-license" to "/v1/licenses/offline",
            "record-usage" to "/v1/usage/record",
            "resolve-entitlements" to "/v1/entitlements/resolve",
            "check-entitlement" to "/v1/entitlements/check",
            "authorize" to "/v1/access/authorize",
            "mcp-gateway" to "/v1/mcp-gateway",
        )

        private val LEGACY = Regex("^/v1/(?:functions/v1/)?([a-z0-9-]+)$|^/functions/v1/([a-z0-9-]+)$")

        fun canonicalUrl(url: HttpUrl): HttpUrl? {
            if (url.host != "api.licenseflow.dev") return null
            val m = LEGACY.find(url.encodedPath) ?: return null
            val name = m.groupValues[1].ifEmpty { m.groupValues[2] }
            val target = PATHS[name] ?: return null
            return url.newBuilder().encodedPath(target).build()
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val canonical = canonicalUrl(original.url) ?: return chain.proceed(original)
        val res = chain.proceed(original.newBuilder().url(canonical).build())
        // A 404 from the gateway itself has no X-LicenseFlow-Route header: fall back once.
        if (res.code == 404 && res.header("X-LicenseFlow-Route") == null) {
            res.close()
            return chain.proceed(original)
        }
        return res
    }
}
