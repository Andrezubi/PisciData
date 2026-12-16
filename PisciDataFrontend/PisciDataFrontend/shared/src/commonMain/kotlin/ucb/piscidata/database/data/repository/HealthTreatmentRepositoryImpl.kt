package ucb.piscidata.database.data.repository

import ucb.piscidata.database.data.dto.CreateHealthTreatmentRequestDto
import ucb.piscidata.database.data.dto.HealthTreatmentDto
import ucb.piscidata.database.data.dto.UpdateHealthTreatmentRequestDto
import ucb.piscidata.database.data.service.HealthTreatmentService
import ucb.piscidata.database.domain.repository.HealthTreatmentRepository

class HealthTreatmentRepositoryImpl(
    private val service: HealthTreatmentService
) : HealthTreatmentRepository {
    override suspend fun getByFarm(farmId: Int): Result<List<HealthTreatmentDto>> = service.getByFarm(farmId)
    override suspend fun create(request: CreateHealthTreatmentRequestDto): Result<Unit> = service.create(request)
    override suspend fun update(id: Int, request: UpdateHealthTreatmentRequestDto): Result<Unit> = service.update(id, request)
    override suspend fun delete(id: Int): Result<Unit> = service.delete(id)
}

