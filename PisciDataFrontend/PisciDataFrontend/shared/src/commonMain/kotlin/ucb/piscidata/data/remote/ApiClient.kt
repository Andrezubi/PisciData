package ucb.piscidata.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.plugins.plugin
import io.ktor.client.request.header
import io.ktor.client.statement.discardRemaining
import io.ktor.http.HttpHeaders
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import ucb.piscidata.session.SessionManager

object ApiClient {
    var sessionManager: SessionManager? = null

    val client = HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                }
            )
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 15000
        }
        install(Logging) {
            logger = Logger.SIMPLE
            level = LogLevel.ALL
        }
        defaultRequest {
            headers[BackendConfig.NGROK_SKIP_WARNING_HEADER] =
                BackendConfig.NGROK_SKIP_WARNING_VALUE
            if (headers[HttpHeaders.Authorization] == null) {
                val token = sessionManager?.getToken()
                if (!token.isNullOrBlank()) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }
        }
    }.apply {
        plugin(HttpSend).intercept { request ->
            // Health checks must never recurse into backend discovery.
            if (request.attributes.contains(SkipBackendRecoveryAttribute)) {
                return@intercept execute(request)
            }

            var attemptedUrl = request.url.toString()
            var alreadyRetried = request.attributes.contains(BackendRecoveryRetryAttribute)

            while (true) {
                val call = try {
                    execute(request)
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    val newBaseUrl = if (alreadyRetried) {
                        null
                    } else {
                        BackendConnectionManager.handleFailure(attemptedUrl, error)
                    }
                    if (newBaseUrl != null &&
                        BackendConnectionManager.isIdempotent(request.method)
                    ) {
                        val retargeted = BackendConnectionManager.retargetUrl(
                            failedUrl = attemptedUrl,
                            newBaseUrl = newBaseUrl
                        )
                        if (retargeted != null) {
                            request.attributes.put(BackendRecoveryRetryAttribute, true)
                            request.url.takeFrom(retargeted)
                            attemptedUrl = request.url.toString()
                            alreadyRetried = true
                            continue
                        }
                    }
                    throw error
                }

                val status = call.response.status.value
                if (!BackendConnectionManager.isGatewayFailure(status)) {
                    return@intercept call
                }

                val newBaseUrl = if (alreadyRetried) {
                    null
                } else {
                    BackendConnectionManager.handleFailure(
                        failedUrl = attemptedUrl,
                        cause = null,
                        responseStatus = status
                    )
                }
                if (newBaseUrl != null &&
                    BackendConnectionManager.isIdempotent(request.method)
                ) {
                    val retargeted = BackendConnectionManager.retargetUrl(
                        failedUrl = attemptedUrl,
                        newBaseUrl = newBaseUrl
                    )
                    if (retargeted != null) {
                        call.response.discardRemaining()
                        request.attributes.put(BackendRecoveryRetryAttribute, true)
                        request.url.takeFrom(retargeted)
                        attemptedUrl = request.url.toString()
                        alreadyRetried = true
                        continue
                    }
                }

                return@intercept call
            }
            @Suppress("UNREACHABLE_CODE")
            error("Unreachable")
        }
    }
}
