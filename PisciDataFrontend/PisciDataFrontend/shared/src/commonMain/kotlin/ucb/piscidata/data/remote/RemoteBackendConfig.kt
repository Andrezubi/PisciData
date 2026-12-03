package ucb.piscidata.data.remote

import kotlinx.coroutines.flow.StateFlow

/**
 * Compatibility facade over [BackendConnectionManager].
 *
 * It keeps the old [urlsFor] / [remoteBaseUrl] API used by the services so the
 * networking layer does not need to be rewritten. The manager is the single
 * source of truth for the active backend and for failover.
 */
object RemoteBackendConfig {
    @Deprecated("Use BackendConfig.REMOTE_URL through BackendConnectionManager")
    const val DEFAULT_REMOTE_URL: String = ""

    val LOCAL_FALLBACK_URLS: List<String>
        get() = platformLocalBackendUrls()

    /** The optional manually configured server. Empty when automatic mode is used. */
    val remoteBaseUrl: StateFlow<String>
        get() = BackendConnectionManager.customBaseUrl

    val isRemoteEnabled: Boolean
        get() = remoteBaseUrl.value.isNotBlank()

    val activeBaseUrl: String
        get() = BackendConnectionManager.activeBaseUrl

    val status: StateFlow<ConnectionStatus>
        get() = BackendConnectionManager.status

    fun setRemoteBaseUrl(url: String) {
        BackendConnectionManager.setCustomBaseUrl(url)
    }

    /**
     * Returns the active URL for [path]. Kept as a list for compatibility with
     * the existing service loops; the Ktor send interceptor handles failover
     * centrally, so there is exactly one active attempt per request.
     */
    fun urlsFor(path: String): List<String> = BackendConnectionManager.urlsFor(path)

    fun urlForPath(path: String): String = BackendConnectionManager.urlForPath(path)
}
