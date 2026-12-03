package ucb.piscidata.data.remote

/**
 * Single source of truth for the backend locations used by PisciData.
 *
 * The remote ngrok endpoint is always tried first. The local endpoint is the
 * fallback and is resolved by each platform because its meaning changes
 * between an Android emulator, a physical device and an iOS simulator.
 */
object BackendConfig {
    const val REMOTE_URL: String = "https://vertical-bucket-oxymoron.ngrok-free.dev/"
    const val LOCAL_URL: String = "http://127.0.0.1:5007/"
    const val LOCAL_HTTPS_FALLBACK_URL: String = "https://127.0.0.1:7190/"

    /**
     * The sample WeatherForecast controller is anonymous, read-only and does
     * not touch the database, so it is safe to use as a health check.
     */
    const val HEALTH_CHECK_PATH: String = "/weatherforecast"

    const val NGROK_SKIP_WARNING_HEADER: String = "ngrok-skip-browser-warning"
    const val NGROK_SKIP_WARNING_VALUE: String = "true"

    const val HEALTH_CHECK_TIMEOUT_MS: Long = 4_000L

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isBlank()) return ""
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun endpoint(baseUrl: String, path: String): String {
        val base = normalizeBaseUrl(baseUrl)
        return when {
            path.startsWith("/") || path.startsWith("?") -> "$base$path"
            else -> "$base/$path"
        }
    }

    fun candidates(customBaseUrl: String? = null): List<BackendTarget> {
        val remote = BackendTarget(normalizeBaseUrl(REMOTE_URL), BackendKind.REMOTE)
        val custom = normalizeBaseUrl(customBaseUrl.orEmpty())
        return buildList {
            add(remote)
            if (custom.isNotBlank() && custom != remote.url) {
                add(BackendTarget(custom, BackendKind.CUSTOM))
            }
            platformLocalBackendUrls().forEach { localUrl ->
                add(BackendTarget(normalizeBaseUrl(localUrl), BackendKind.LOCAL))
            }
        }.distinctBy { it.url }
    }

    fun baseUrlOf(url: String, candidates: List<BackendTarget>): String? =
        candidates
            .map { it.url }
            .firstOrNull { base ->
                url == base || url.startsWith("$base/") || url.startsWith("$base?")
            }

    fun relativePath(url: String, baseUrl: String): String {
        val path = url.removePrefix(normalizeBaseUrl(baseUrl))
        return when {
            path.startsWith("/") || path.startsWith("?") -> path
            else -> "/$path"
        }
    }
}

enum class BackendKind(val displayName: String) {
    REMOTE("Remoto"),
    LOCAL("Local"),
    CUSTOM("Personalizado")
}

data class BackendTarget(
    val url: String,
    val kind: BackendKind
)

sealed interface ConnectionStatus {
    data object Connecting : ConnectionStatus
    data class Connected(val target: BackendTarget) : ConnectionStatus
    data object Disconnected : ConnectionStatus
}

/**
 * Platform-specific local addresses. Kept separate only because loopback
 * means different things on an Android emulator, a physical device and iOS.
 */
expect fun platformLocalBackendUrls(): List<String>
