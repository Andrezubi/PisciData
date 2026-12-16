package ucb.piscidata.farm.domain.usecase

import ucb.piscidata.farm.domain.model.Farm
import ucb.piscidata.farm.domain.repository.FarmRepository

class UpdateFarmUseCase(
    private val repository: FarmRepository
) {
    suspend operator fun invoke(
        farmId: Int,
        ownerUserId: Int,
        name: String,
        description: String?,
        address: String?,
        latitude: Double?,
        longitude: Double?
    ): Result<Farm> = repository.updateFarm(farmId, ownerUserId, name, description, address, latitude, longitude)
}

