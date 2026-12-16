package ucb.piscidata.database.domain.repository

import ucb.piscidata.database.data.dto.CreateHealthTreatmentRequestDto
import ucb.piscidata.database.data.dto.HealthTreatmentDto
import ucb.piscidata.database.data.dto.UpdateHealthTreatmentRequestDto

interface HealthTreatmentRepository {
    suspend fun getByFarm(farmId: Int): Result<List<HealthTreatmentDto>>
    suspend fun create(request: CreateHealthTreatmentRequestDto): Result<Unit>
    suspend fun update(id: Int, request: UpdateHealthTreatmentRequestDto): Result<Unit>
    suspend fun delete(id: Int): Result<Unit>
}

