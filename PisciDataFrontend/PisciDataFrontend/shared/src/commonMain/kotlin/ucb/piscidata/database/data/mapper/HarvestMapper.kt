package ucb.piscidata.database.data.mapper

import ucb.piscidata.database.data.dto.HarvestDetailResponseDto
import ucb.piscidata.database.domain.model.HarvestRecord

fun HarvestDetailResponseDto.toRecord(): HarvestRecord {
    val calcAvg = averageWeightGrams ?: if (totalWeightKg != null && fishCount > 0) (totalWeightKg * 1000.0) / fishCount else null
    return HarvestRecord(
        id = id,
        productionCycleId = productionCycleId,
        harvestDate = harvestDate,
        fishCount = fishCount,
        totalWeightKg = totalWeightKg,
        averageWeightGrams = calcAvg,
        harvestType = harvestType,
        observations = observations
    )
}
