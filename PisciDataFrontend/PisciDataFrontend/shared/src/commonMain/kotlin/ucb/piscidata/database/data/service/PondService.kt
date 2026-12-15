package ucb.piscidata.database.data.service

import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.database.data.dto.CreatePondRequestDto
import ucb.piscidata.database.data.dto.PondResponseDto
import ucb.piscidata.database.data.mapper.toModel
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.session.SessionManager

private const val PONDS_ENDPOINT = "/api/ponds"

class PondService(
    private val productionCycleService: ProductionCycleService,
    private val http: RemoteHttpExecutor,
    private val sessionManager: SessionManager
) {
    suspend fun getPonds(): Result<List<Pond>> {
        val farmId = sessionManager.selectedFarmId.value
        val activeCycles = productionCycleService.getActiveCycleDtos(farmId)
        return http.get<List<PondResponseDto>>(PONDS_ENDPOINT, "cargar estanques").map { dtos ->
            dtos.filter { it.farmId == farmId }.map { it.toModel(activeCycles) }
        }.recover { emptyList() }
    }

    suspend fun createPond(
        code: String,
        name: String?,
        shape: String?,
        width: Double?,
        length: Double?,
        diameter: Double?,
        depth: Double?,
        area: Double?,
        description: String?
    ): Result<Unit> = http.postUnit(
        path = PONDS_ENDPOINT,
        body = CreatePondRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            code = code,
            name = name,
            shape = shape,
            width = width,
            length = length,
            diameter = diameter,
            depth = depth,
            area = area,
            description = description
        ),
        errorLabel = "crear estanque"
    )

    suspend fun updatePond(
        id: Int,
        code: String,
        name: String?,
        shape: String?,
        depth: Double?,
        area: Double?,
        description: String? = null
    ): Result<Unit> = http.putUnit(
        path = "$PONDS_ENDPOINT/$id",
        body = CreatePondRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            code = code,
            name = name,
            shape = shape,
            depth = depth,
            area = area,
            description = description
        ),
        errorLabel = "actualizar estanque"
    )
}
