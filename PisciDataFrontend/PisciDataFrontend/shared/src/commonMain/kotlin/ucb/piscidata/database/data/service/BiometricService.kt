package ucb.piscidata.database.data.service

import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.koin.mp.KoinPlatform
import ucb.piscidata.data.remote.ApiClient
import ucb.piscidata.data.remote.RemoteBackendConfig
import ucb.piscidata.database.data.dto.BiometricCycleContextResponseDto
import ucb.piscidata.database.data.dto.BiometricResponseDto
import ucb.piscidata.database.data.dto.CreateBiometricRequestDto
import ucb.piscidata.database.data.mapper.toModel
import ucb.piscidata.database.data.mapper.toRecord
import ucb.piscidata.database.domain.model.BiometricCycleContext
import ucb.piscidata.database.domain.model.BiometricRecord
import ucb.piscidata.session.SessionManager

class BiometricService {
    private val client = ApiClient.client
    private val sessionManager: SessionManager by lazy { KoinPlatform.getKoin().get() }

    suspend fun getBiometricsByCycle(cycleId: Int): Result<List<BiometricRecord>> {
        val token = sessionManager.token.value
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor("/api/biometrics/cycle/$cycleId")) {
            try {
                val response = client.get(url) {
                    if (!token.isNullOrBlank()) {
                        header("Authorization", "Bearer $token")
                    }
                }
                if (response.status.value in 200..299) {
                    val dtos: List<BiometricResponseDto> = response.body()
                    return Result.success(dtos.map { it.toRecord() })
                }
                lastError = Exception("Error ${response.status.value}: ${response.bodyAsText()}")
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo obtener el historial biométrico"))
    }

    suspend fun getCycleContext(cycleId: Int): Result<BiometricCycleContext> {
        val token = sessionManager.token.value
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor("/api/biometrics/cycle/$cycleId/context")) {
            try {
                val response = client.get(url) {
                    if (!token.isNullOrBlank()) {
                        header("Authorization", "Bearer $token")
                    }
                }
                if (response.status.value in 200..299) {
                    val dto: BiometricCycleContextResponseDto = response.body()
                    return Result.success(dto.toModel())
                }
                lastError = Exception("Error ${response.status.value}: ${response.bodyAsText()}")
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo obtener el contexto del ciclo"))
    }

    suspend fun createBiometric(request: CreateBiometricRequestDto): Result<BiometricRecord> {
        val token = sessionManager.token.value
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor("/api/biometrics")) {
            try {
                val response = client.post(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) {
                        header("Authorization", "Bearer $token")
                    }
                    setBody(request)
                }
                if (response.status.value in 200..299) {
                    val dto: BiometricResponseDto = response.body()
                    return Result.success(dto.toRecord())
                }
                lastError = Exception(response.bodyAsText().ifBlank { "Error ${response.status.value}" })
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo registrar la biometría"))
    }

    suspend fun deleteBiometric(id: Int): Result<Unit> {
        val token = sessionManager.token.value
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor("/api/biometrics/$id")) {
            try {
                val response = client.delete(url) {
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                }
                if (response.status.value in 200..299 || response.status.value == 204) {
                    return Result.success(Unit)
                }
                if (response.status.value in 400..499) {
                    return Result.failure(Exception("No se pudo eliminar la biometría (HTTP ${response.status.value})"))
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo eliminar la biometría"))
    }
}
