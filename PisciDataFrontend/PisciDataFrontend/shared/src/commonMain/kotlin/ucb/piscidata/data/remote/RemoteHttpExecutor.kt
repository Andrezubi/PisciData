package ucb.piscidata.data.remote

import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import ucb.piscidata.session.SessionManager

/**
 * Ejecutor HTTP único con respaldo híbrido (local/nube) y autenticación Bearer centralizada.
 * Evita duplicar loops de fallback, headers y validaciones HTTP en cada servicio.
 */
class RemoteHttpExecutor(
    val sessionManager: SessionManager
) {
    val client = ApiClient.client

    suspend inline fun <reified T> get(path: String, errorLabel: String): Result<T> =
        execute(path, errorLabel, { it.body<T>() }) { url, token ->
            client.get(url) { applyAuth(token) }
        }

    suspend inline fun <reified B> postUnit(path: String, body: B, errorLabel: String): Result<Unit> =
        execute(path, errorLabel, {}) { url, token ->
            client.post(url) { applyAuth(token); contentType(ContentType.Application.Json); setBody(body) }
        }

    suspend inline fun <reified B> putUnit(path: String, body: B, errorLabel: String): Result<Unit> =
        execute(path, errorLabel, {}) { url, token ->
            client.put(url) { applyAuth(token); contentType(ContentType.Application.Json); setBody(body) }
        }

    suspend inline fun <reified B> patchUnit(path: String, body: B, errorLabel: String): Result<Unit> =
        execute(path, errorLabel, {}) { url, token ->
            client.patch(url) { applyAuth(token); contentType(ContentType.Application.Json); setBody(body) }
        }

    suspend fun patchEmpty(path: String, errorLabel: String): Result<Unit> =
        execute(path, errorLabel, {}) { url, token ->
            client.patch(url) { applyAuth(token) }
        }

    suspend fun deleteUnit(path: String, errorLabel: String): Result<Unit> =
        execute(path, errorLabel, {}) { url, token ->
            client.delete(url) { applyAuth(token) }
        }

    suspend fun <R> execute(
        path: String,
        errorLabel: String,
        onSuccess: suspend (HttpResponse) -> R,
        request: suspend (url: String, token: String?) -> HttpResponse
    ): Result<R> {
        val token = sessionManager.token.value
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor(path)) {
            try {
                val response = request(url, token)
                val code = response.status.value
                if (code in HTTP_SUCCESS_RANGE) return Result.success(onSuccess(response))
                if (code in HTTP_CLIENT_ERROR_RANGE) {
                    return Result.failure(Exception("Error al $errorLabel (HTTP $code)"))
                }
                lastError = Exception("Error del servidor al $errorLabel (HTTP $code)")
            } catch (ex: Exception) {
                lastError = ex
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo $errorLabel"))
    }

    fun HttpRequestBuilder.applyAuth(token: String?) {
        if (!token.isNullOrBlank()) header(AUTH_HEADER, "$BEARER_PREFIX$token")
    }

    private companion object {
        const val AUTH_HEADER = "Authorization"
        const val BEARER_PREFIX = "Bearer "
        val HTTP_SUCCESS_RANGE = 200..299
        val HTTP_CLIENT_ERROR_RANGE = 400..499
    }
}

