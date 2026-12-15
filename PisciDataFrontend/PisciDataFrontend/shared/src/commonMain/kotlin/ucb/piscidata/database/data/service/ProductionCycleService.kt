package ucb.piscidata.database.data.service

import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.database.data.dto.CreateProductionCycleRequestDto
import ucb.piscidata.database.data.dto.ProductionCycleResponseDto
import ucb.piscidata.database.data.dto.UpdateProductionCycleRequestDto
import ucb.piscidata.database.data.mapper.toRecord
import ucb.piscidata.database.domain.model.CicloRecord
import ucb.piscidata.database.domain.model.SpeciesModel
import ucb.piscidata.util.DateTimeUtil

private const val CYCLES_ENDPOINT = "/api/productioncycles"

class ProductionCycleService(
    private val http: RemoteHttpExecutor
) {
    private val loadedCiclos = mutableListOf<CicloRecord>()

    suspend fun getCiclos(farmId: Int): Result<List<CicloRecord>> =
        http.get<List<ProductionCycleResponseDto>>("$CYCLES_ENDPOINT/farm/$farmId", "cargar ciclos")
            .map { dtos ->
                val records = dtos.map { dto ->
                    val existing = loadedCiclos.find { it.numericId == dto.id }
                    dto.toRecord().copy(isExpanded = existing?.isExpanded ?: false)
                }
                loadedCiclos.clear()
                loadedCiclos.addAll(records)
                loadedCiclos.toList()
            }.recover { emptyList() }

    suspend fun getActiveCycleDtos(farmId: Int): List<ProductionCycleResponseDto> =
        http.get<List<ProductionCycleResponseDto>>("$CYCLES_ENDPOINT/farm/$farmId", "cargar ciclos activos")
            .getOrDefault(emptyList())

    suspend fun createProductionCycle(
        pondId: Int,
        speciesId: Int,
        startDate: String,
        initialFishCount: Int?,
        initialAverageWeightGrams: Double?,
        initialAgeDays: Int?,
        observations: String?
    ): Result<Unit> = http.postUnit(
        path = CYCLES_ENDPOINT,
        body = CreateProductionCycleRequestDto(
            pondId = pondId,
            speciesId = speciesId,
            startDate = startDate,
            initialFishCount = initialFishCount,
            initialAverageWeightGrams = initialAverageWeightGrams,
            initialAgeDays = initialAgeDays,
            observations = observations
        ),
        errorLabel = "crear ciclo productivo"
    )

    suspend fun updateProductionCycle(
        cycleId: Int,
        pondId: Int,
        speciesId: Int,
        startDate: String,
        endDate: String?,
        initialFishCount: Int?,
        initialAverageWeightGrams: Double?,
        initialAgeDays: Int?,
        observations: String?
    ): Result<Unit> = http.putUnit(
        path = "$CYCLES_ENDPOINT/$cycleId",
        body = UpdateProductionCycleRequestDto(
            pondId = pondId,
            speciesId = speciesId,
            startDate = startDate,
            endDate = endDate,
            initialFishCount = initialFishCount,
            initialAverageWeightGrams = initialAverageWeightGrams,
            initialAgeDays = initialAgeDays,
            observations = observations
        ),
        errorLabel = "actualizar ciclo productivo"
    )

    suspend fun finalizeProductionCycle(cycleId: Int, pondId: Int, speciesId: Int, startDate: String): Result<Unit> =
        updateProductionCycle(
            cycleId = cycleId,
            pondId = pondId,
            speciesId = speciesId,
            startDate = startDate,
            endDate = DateTimeUtil.todayIsoDate(),
            initialFishCount = null,
            initialAverageWeightGrams = null,
            initialAgeDays = null,
            observations = null
        )

    suspend fun saveCiclo(ciclo: CicloRecord): Result<Unit> = Result.success(Unit)

    suspend fun deleteCiclo(id: String): Result<Unit> {
        loadedCiclos.removeAll { it.id == id }
        return Result.success(Unit)
    }

    suspend fun toggleCicloExpand(id: String): Result<List<CicloRecord>> {
        val index = loadedCiclos.indexOfFirst { it.id == id }
        if (index >= 0) {
            loadedCiclos[index] = loadedCiclos[index].copy(isExpanded = !loadedCiclos[index].isExpanded)
        }
        return Result.success(loadedCiclos.toList())
    }

    suspend fun getSpecies(): Result<List<SpeciesModel>> = Result.success(DEFAULT_SPECIES)

    private companion object {
        val DEFAULT_SPECIES = listOf(
            SpeciesModel(1, "Tilapia nilótica"),
            SpeciesModel(2, "Trucha arcoíris"),
            SpeciesModel(3, "Cachama blanca"),
            SpeciesModel(4, "Pacú"),
            SpeciesModel(5, "Tambaquí")
        )
    }
}
