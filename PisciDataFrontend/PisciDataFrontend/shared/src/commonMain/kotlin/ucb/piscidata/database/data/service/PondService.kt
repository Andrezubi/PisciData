package ucb.piscidata.database.data.service

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.koin.mp.KoinPlatform
import ucb.piscidata.data.remote.ApiClient
import ucb.piscidata.data.remote.RemoteBackendConfig
import ucb.piscidata.database.data.dto.CreatePondRequestDto
import ucb.piscidata.database.data.dto.PondResponseDto
import ucb.piscidata.database.data.mapper.toModel
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.session.SessionManager

class PondService(
    private val productionCycleService: ProductionCycleService
) {
    private val client = ApiClient.client
    private val sessionManager: SessionManager by lazy { KoinPlatform.getKoin().get() }

    private val pondUrls: List<String>
        get() = RemoteBackendConfig.urlsFor("/api/ponds")

    suspend fun getPonds(): Result<List<Pond>> {
        val token = sessionManager.token.value
        val farmId = sessionManager.selectedFarmId.value

        val activeCycles = productionCycleService.getActiveCycleDtos(farmId)

        for (url in pondUrls) {
            try {
                val response = client.get(url) {
                    if (!token.isNullOrBlank()) {
                        header("Authorization", "Bearer $token")
                    }
                }
                if (response.status.value in 200..299) {
                    val dtos: List<PondResponseDto> = response.body()
                    val farmPonds = dtos.filter { it.farmId == farmId }
                    return Result.success(farmPonds.map { it.toModel(activeCycles) })
                }
            } catch (_: Exception) {}
        }
        return Result.success(emptyList())
    }

    suspend fun createPond(code: String, name: String?, shape: String?, width: Double?, length: Double?, diameter: Double?, depth: Double?, area: Double?, description: String?): Result<Unit> {
        val token = sessionManager.token.value
        val farmId = sessionManager.selectedFarmId.value
        val dto = CreatePondRequestDto(
            farmId = farmId,
            code = code,
            name = name,
            shape = shape,
            width = width,
            length = length,
            diameter = diameter,
            depth = depth,
            area = area,
            description = description
        )
        for (url in pondUrls) {
            try {
                val response = client.post(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    setBody(dto)
                }
                if (response.status.value in 200..299) return Result.success(Unit)
            } catch (_: Exception) {}
        }
        return Result.success(Unit)
    }

    suspend fun updatePond(
        id: Int,
        code: String,
        name: String?,
        shape: String?,
        depth: Double?,
        area: Double?,
        description: String? = null
    ): Result<Unit> {
        val token = sessionManager.token.value
        val farmId = sessionManager.selectedFarmId.value
        val dto = CreatePondRequestDto(
            farmId = farmId,
            code = code,
            name = name,
            shape = shape,
            depth = depth,
            area = area,
            description = description
        )
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor("/api/ponds/$id")) {
            try {
                val response = client.put(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    setBody(dto)
                }
                if (response.status.value in 200..299) return Result.success(Unit)
                if (response.status.value in 400..499) {
                    return Result.failure(Exception("Error al actualizar estanque (HTTP ${response.status.value})"))
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo actualizar el estanque"))
    }
}
