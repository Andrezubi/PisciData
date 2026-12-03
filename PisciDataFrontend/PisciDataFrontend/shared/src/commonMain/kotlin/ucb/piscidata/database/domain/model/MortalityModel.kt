package ucb.piscidata.database.domain.model

data class MortalityRecord(
    val id: Int,
    val productionCycleId: Int,
    val mortalityDate: String,
    val deadFishCount: Int,
    val cause: String?,
    val observedSigns: String?,
    val observations: String?
)
