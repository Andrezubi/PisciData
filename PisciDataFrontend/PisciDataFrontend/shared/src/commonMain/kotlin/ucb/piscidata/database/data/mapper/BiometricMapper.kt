package ucb.piscidata.database.data.mapper

import ucb.piscidata.database.data.dto.BiometricCycleContextResponseDto
import ucb.piscidata.database.data.dto.BiometricResponseDto
import ucb.piscidata.database.data.dto.BiometricSampleResponseDto
import ucb.piscidata.database.data.dto.FeedingByWeightRuleDto
import ucb.piscidata.database.domain.model.BiometricCycleContext
import ucb.piscidata.database.domain.model.BiometricRecord
import ucb.piscidata.database.domain.model.BiometricSampleRecord
import ucb.piscidata.database.domain.model.FeedingByWeightRule

fun BiometricSampleResponseDto.toRecord(): BiometricSampleRecord {
    val water = bucketWaterWeightKg ?: 0.0
    val withFish = bucketWithFishWeightKg ?: 0.0
    val totalFish = totalFishWeightKg ?: (withFish - water).coerceAtLeast(0.0)
    val avgGrams = averageWeightGrams ?: if (fishCount > 0) (totalFish * 1000.0) / fishCount else 0.0
    return BiometricSampleRecord(
        id = id,
        biometricsId = biometricsId,
        sampleNumber = sampleNumber,
        bucketWaterWeightKg = water,
        bucketWithFishWeightKg = withFish,
        fishCount = fishCount,
        totalFishWeightKg = totalFish,
        averageWeightGrams = avgGrams
    )
}

fun BiometricResponseDto.toRecord(): BiometricRecord {
    return BiometricRecord(
        id = id,
        productionCycleId = productionCycleId,
        measurementDate = measurementDate,
        averageWeightGrams = averageWeightGrams ?: 0.0,
        biomassKg = biomassKg ?: 0.0,
        calculatedFeedKg = calculatedFeedKg ?: 0.0,
        healthStatus = healthStatus,
        observations = observations,
        samples = samples.map { it.toRecord() }
    )
}

fun FeedingByWeightRuleDto.toModel(): FeedingByWeightRule {
    return FeedingByWeightRule(
        speciesId = speciesId,
        minimumWeightGrams = minimumWeightGrams,
        maximumWeightGrams = maximumWeightGrams,
        feedingRatePercentage = feedingRatePercentage ?: 0.0,
        feedPhase = feedPhase,
        dailyMeals = dailyMeals
    )
}

fun BiometricCycleContextResponseDto.toModel(): BiometricCycleContext {
    return BiometricCycleContext(
        productionCycleId = productionCycleId,
        pondName = pondName,
        speciesId = speciesId,
        speciesName = speciesName,
        initialFishCount = initialFishCount,
        deadFishCount = deadFishCount,
        harvestedFishCount = harvestedFishCount,
        currentFishCount = currentFishCount,
        isActive = isActive,
        feedingRules = feedingRules.map { it.toModel() }
    )
}
