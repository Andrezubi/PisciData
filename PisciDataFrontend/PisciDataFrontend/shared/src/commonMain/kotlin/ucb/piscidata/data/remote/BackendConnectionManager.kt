package ucb.piscidata.data.remote

import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.discardRemaining
import io.ktor.http.HttpMethod
import io.ktor.util.AttributeKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Resolves and keeps the active PisciData backend.
 *
 * Discovery is intentionally ordered: ngrok first, then the platform local
 * address, then an optional manually configured server. Runtime failures only
 * trigger a retry for idempotent requests; POST/PUT/PATCH/DELETE requests are
 * never resent automatically.
 */
object BackendConnectionManager {
    private val discoveryMutex = Mutex()

    private val _status = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Connecting)
    val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    private val _activeTarget = MutableStateFlow<BackendTarget?>(null)
    val activeTarget: StateFlow<BackendTarget?> = _activeTarget.asStateFlow()

    private val _customBaseUrl = MutableStateFlow("")
    val customBaseUrl: StateFlow<String> = _customBaseUrl.asStateFlow()

    val activeBaseUrl: String
        get() = _activeTarget.value?.url
            ?: BackendConfig.normalizeBaseUrl(BackendConfig.REMOTE_URL)

    fun setCustomBaseUrl(url: String) {
        _customBaseUrl.value = BackendConfig.normalizeBaseUrl(url)
    }

    /**
     * Every service receives only the currently selected base URL. Failover is
     * handled centrally by the Ktor send interceptor, so a service never loops
     * over candidates or accidentally repeats a write request.
     */
    fun urlsFor(path: String): List<String> = listOf(urlForPath(path))

    fun urlForPath(path: String): String =
        BackendConfig.endpoint(activeBaseUrl, path)

    suspend fun discover(): BackendTarget? = discoveryMutex.withLock {
        _status.value = ConnectionStatus.Connecting
        val candidates = BackendConfig.candidates(_customBaseUrl.value)

        for (candidate in candidates) {
            if (isReachable(candidate)) {
                _activeTarget.value = candidate
                _status.value = ConnectionStatus.Connected(candidate)
                return@withLock candidate
            }
        }

        _activeTarget.value = null
        _status.value = ConnectionStatus.Disconnected
        null
    }

    /**
     * Called after a transport error or a gateway error. It switches the active
     * backend when the alternative is reachable and returns the new base URL.
     */
    suspend fun handleFailure(
        failedUrl: String,
        cause: Throwable?,
        responseStatus: Int? = null
    ): String? {
        if (!isAvailabilityFailure(cause, responseStatus)) return null

        val candidates = BackendConfig.candidates(_customBaseUrl.value)
        val failedBaseUrl = BackendConfig.baseUrlOf(failedUrl, candidates) ?: return null
        val newTarget = discover() ?: return null
        if (BackendConfig.normalizeBaseUrl(newTarget.url) == failedBaseUrl) return null
        return newTarget.url
    }

    fun retargetUrl(failedUrl: String, newBaseUrl: String): String? {
        val failedBaseUrl = BackendConfig.baseUrlOf(
            failedUrl,
            BackendConfig.candidates(_customBaseUrl.value)
        ) ?: return null
        val path = BackendConfig.relativePath(failedUrl, failedBaseUrl)
        return BackendConfig.endpoint(newBaseUrl, path)
    }

    fun isAvailabilityFailure(cause: Throwable?, responseStatus: Int?): Boolean {
        if (responseStatus != null) {
            // 502/503/504 usually mean the tunnel or reverse proxy is up but the
            // backend is unreachable. A 500 is an application error, not an
            // offline backend, so it must not trigger a switch.
            return responseStatus in 502..504
        }
        val error = cause ?: return false
        return error !is CancellationException
    }

    fun isGatewayFailure(responseStatus: Int): Boolean =
        responseStatus in 502..504

    fun isIdempotent(method: HttpMethod): Boolean =
        method == HttpMethod.Get || method == HttpMethod.Head || method == HttpMethod.Options

    private suspend fun isReachable(target: BackendTarget): Boolean {
        return try {
            val response = ApiClient.client.get(
                BackendConfig.endpoint(target.url, BackendConfig.HEALTH_CHECK_PATH)
            ) {
                attributes.put(SkipBackendRecoveryAttribute, true)
                header(
                    BackendConfig.NGROK_SKIP_WARNING_HEADER,
                    BackendConfig.NGROK_SKIP_WARNING_VALUE
                )
                timeout {
                    requestTimeoutMillis = BackendConfig.HEALTH_CHECK_TIMEOUT_MS
                    connectTimeoutMillis = BackendConfig.HEALTH_CHECK_TIMEOUT_MS
                    socketTimeoutMillis = BackendConfig.HEALTH_CHECK_TIMEOUT_MS
                }
            }
            val healthy = response.status.value in 200..299
            response.discardRemaining()
            healthy
        } catch (_: Exception) {
            false
        }
    }
}

internal val SkipBackendRecoveryAttribute = AttributeKey<Boolean>("PisciDataSkipBackendRecovery")
internal val BackendRecoveryRetryAttribute = AttributeKey<Boolean>("PisciDataBackendRecoveryRetry")
