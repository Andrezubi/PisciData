package ucb.piscidata.database.data.service

import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.database.data.dto.CreateHealthTreatmentRequestDto
import ucb.piscidata.database.data.dto.HealthTreatmentDto
import ucb.piscidata.database.data.dto.UpdateHealthTreatmentRequestDto

class HealthTreatmentService(
    private val http: RemoteHttpExecutor
) {
    suspend fun getByFarm(farmId: Int): Result<List<HealthTreatmentDto>> =
        http.get("/api/HealthTreatments/farm/$farmId", "cargar historial sanitario")

    suspend fun create(request: CreateHealthTreatmentRequestDto): Result<Unit> =
        http.postUnit("/api/HealthTreatments", request, "registrar evento sanitario")

    suspend fun update(id: Int, request: UpdateHealthTreatmentRequestDto): Result<Unit> =
        http.putUnit("/api/HealthTreatments/$id", request, "actualizar evento sanitario")

    suspend fun delete(id: Int): Result<Unit> =
        http.deleteUnit("/api/HealthTreatments/$id", "eliminar evento sanitario")
}

