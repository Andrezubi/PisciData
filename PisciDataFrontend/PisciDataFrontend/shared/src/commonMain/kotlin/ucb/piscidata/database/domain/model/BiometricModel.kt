package ucb.piscidata.database.domain.model

data class BiometricSampleRecord(
    val id: Int,
    val biometricsId: Int,
    val sampleNumber: Int,
    val bucketWaterWeightKg: Double,
    val bucketWithFishWeightKg: Double,
    val fishCount: Int,
    val totalFishWeightKg: Double,
    val averageWeightGrams: Double
)

data class BiometricRecord(
    val id: Int,
    val productionCycleId: Int,
    val measurementDate: String,
    val averageWeightGrams: Double,
    val biomassKg: Double,
    val calculatedFeedKg: Double,
    val healthStatus: String?,
    val observations: String?,
    val samples: List<BiometricSampleRecord>
)

data class FeedingByWeightRule(
    val speciesId: Int?,
    val minimumWeightGrams: Double,
    val maximumWeightGrams: Double,
    val feedingRatePercentage: Double,
    val feedPhase: String?,
    val dailyMeals: Int?
)

data class BiometricCycleContext(
    val productionCycleId: Int,
    val pondName: String,
    val speciesId: Int,
    val speciesName: String,
    val initialFishCount: Int,
    val deadFishCount: Int,
    val harvestedFishCount: Int,
    val currentFishCount: Int,
    val isActive: Boolean,
    val feedingRules: List<FeedingByWeightRule>
)
