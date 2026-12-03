package ucb.piscidata.database.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class HarvestDetailResponseDto(
    val id: Int,
    val productionCycleId: Int,
    val harvestDate: String,
    val fishCount: Int,
    val totalWeightKg: Double? = null,
    val averageWeightGrams: Double? = null,
    val harvestType: String? = null,
    val observations: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val isActive: Boolean? = null
)

@Serializable
data class CreateHarvestRequestDto(
    val productionCycleId: Int,
    val harvestDate: String,
    val fishCount: Int,
    val totalWeightKg: Double? = null,
    val averageWeightGrams: Double? = null,
    val harvestType: String? = null,
    val observations: String? = null
)
