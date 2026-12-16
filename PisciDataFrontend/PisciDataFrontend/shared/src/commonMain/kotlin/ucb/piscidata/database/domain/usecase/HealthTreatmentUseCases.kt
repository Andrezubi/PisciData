package ucb.piscidata.database.domain.usecase

import ucb.piscidata.database.data.dto.CreateHealthTreatmentRequestDto
import ucb.piscidata.database.data.dto.HealthTreatmentDto
import ucb.piscidata.database.data.dto.UpdateHealthTreatmentRequestDto
import ucb.piscidata.database.domain.repository.HealthTreatmentRepository

class GetHealthTreatmentsUseCase(private val repository: HealthTreatmentRepository) {
    suspend operator fun invoke(farmId: Int): Result<List<HealthTreatmentDto>> = repository.getByFarm(farmId)
}

class CreateHealthTreatmentUseCase(private val repository: HealthTreatmentRepository) {
    suspend operator fun invoke(request: CreateHealthTreatmentRequestDto): Result<Unit> = repository.create(request)
}

class UpdateHealthTreatmentUseCase(private val repository: HealthTreatmentRepository) {
    suspend operator fun invoke(id: Int, request: UpdateHealthTreatmentRequestDto): Result<Unit> = repository.update(id, request)
}

class DeleteHealthTreatmentUseCase(private val repository: HealthTreatmentRepository) {
    suspend operator fun invoke(id: Int): Result<Unit> = repository.delete(id)
}

