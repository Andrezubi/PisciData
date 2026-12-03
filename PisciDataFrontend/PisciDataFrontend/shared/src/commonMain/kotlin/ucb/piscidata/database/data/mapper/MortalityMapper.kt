package ucb.piscidata.database.data.mapper

import ucb.piscidata.database.data.dto.MortalityDetailResponseDto
import ucb.piscidata.database.domain.model.MortalityRecord

fun MortalityDetailResponseDto.toRecord(): MortalityRecord {
    return MortalityRecord(
        id = id,
        productionCycleId = productionCycleId,
        mortalityDate = mortalityDate,
        deadFishCount = deadFishCount,
        cause = cause,
        observedSigns = observedSigns,
        observations = observations
    )
}
