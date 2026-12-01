package ucb.piscidata.database.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class MortalityDetailResponseDto(
    val id: Int,
    val productionCycleId: Int,
    val mortalityDate: String,
    val deadFishCount: Int,
    val cause: String? = null,
    val observedSigns: String? = null,
    val observations: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val isActive: Boolean? = null
)

@Serializable
data class CreateMortalityRequestDto(
    val productionCycleId: Int,
    val mortalityDate: String,
    val deadFishCount: Int,
    val cause: String? = null,
    val observedSigns: String? = null,
    val observations: String? = null
)
