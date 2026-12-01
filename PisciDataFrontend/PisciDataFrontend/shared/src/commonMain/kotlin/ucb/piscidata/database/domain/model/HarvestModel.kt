package ucb.piscidata.database.domain.model

data class HarvestRecord(
    val id: Int,
    val productionCycleId: Int,
    val harvestDate: String,
    val fishCount: Int,
    val totalWeightKg: Double?,
    val averageWeightGrams: Double?,
    val harvestType: String?,
    val observations: String?
)
