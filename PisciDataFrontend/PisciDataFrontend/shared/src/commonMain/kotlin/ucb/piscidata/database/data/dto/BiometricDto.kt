package ucb.piscidata.database.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class BiometricSampleResponseDto(
    val id: Int,
    val biometricsId: Int,
    val sampleNumber: Int,
    val bucketWaterWeightKg: Double? = null,
    val bucketWithFishWeightKg: Double? = null,
    val fishCount: Int,
    val totalFishWeightKg: Double? = null,
    val averageWeightGrams: Double? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val isActive: Boolean? = null
)

@Serializable
data class BiometricResponseDto(
    val id: Int,
    val productionCycleId: Int,
    val measurementDate: String,
    val averageWeightGrams: Double? = null,
    val biomassKg: Double? = null,
    val calculatedFeedKg: Double? = null,
    val healthStatus: String? = null,
    val observations: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val isActive: Boolean? = null,
    val samples: List<BiometricSampleResponseDto> = emptyList()
)

@Serializable
data class FeedingByWeightRuleDto(
    val speciesId: Int? = null,
    val minimumWeightGrams: Double,
    val maximumWeightGrams: Double,
    val feedingRatePercentage: Double? = null,
    val feedPhase: String? = null,
    val dailyMeals: Int? = null
)

@Serializable
data class BiometricCycleContextResponseDto(
    val productionCycleId: Int,
    val pondName: String = "",
    val speciesId: Int,
    val speciesName: String = "",
    val initialFishCount: Int = 0,
    val deadFishCount: Int = 0,
    val harvestedFishCount: Int = 0,
    val currentFishCount: Int = 0,
    val isActive: Boolean = true,
    val feedingRules: List<FeedingByWeightRuleDto> = emptyList()
)

@Serializable
data class CreateBiometricSampleInputDto(
    val bucketWaterWeightKg: Double,
    val bucketWithFishWeightKg: Double,
    val fishCount: Int
)

@Serializable
data class CreateBiometricRequestDto(
    val productionCycleId: Int,
    val measurementDate: String,
    val averageWeightGrams: Double? = null,
    val biomassKg: Double? = null,
    val calculatedFeedKg: Double? = null,
    val healthStatus: String? = null,
    val observations: String? = null,
    val samples: List<CreateBiometricSampleInputDto>
)
