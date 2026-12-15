package ucb.piscidata.database.data.service

import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.database.data.dto.*
import ucb.piscidata.database.data.mapper.toModel
import ucb.piscidata.database.domain.model.InvItem
import ucb.piscidata.session.SessionManager

class InventoryService(
    private val http: RemoteHttpExecutor,
    private val sessionManager: SessionManager
) {
    suspend fun getInventory(): Result<List<InvItem>> {
        val items = mutableListOf<InvItem>()
        http.get<List<FeedResponseDto>>(InventoryIdCodec.FEEDS_ENDPOINT, "cargar alimentos")
            .onSuccess { feeds -> items.addAll(feeds.map { it.toModel() }) }
        http.get<List<SupplyResponseDto>>(InventoryIdCodec.SUPPLIES_ENDPOINT, "cargar suministros")
            .onSuccess { supplies -> items.addAll(supplies.map { it.toModel() }) }
        return Result.success(items)
    }

    suspend fun createFeed(
        brand: String,
        productName: String?,
        phase: String?,
        proteinPercentage: Double?,
        pelletSizeMm: Double?,
        stockKg: Double?,
        minimumStockKg: Double?
    ): Result<Unit> = http.postUnit(
        path = InventoryIdCodec.FEEDS_ENDPOINT,
        body = CreateFeedRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            brand = brand,
            productName = productName,
            phase = phase,
            proteinPercentage = proteinPercentage,
            pelletSizeMm = pelletSizeMm,
            stockKg = stockKg,
            minimumStockKg = minimumStockKg
        ),
        errorLabel = "registrar alimento"
    )

    suspend fun createSupply(
        name: String,
        category: String?,
        quantity: Double,
        unit: String,
        minimumStock: Double?
    ): Result<Unit> = http.postUnit(
        path = InventoryIdCodec.SUPPLIES_ENDPOINT,
        body = CreateSupplyRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            name = name,
            category = category,
            quantity = quantity,
            unit = unit,
            minimumStock = minimumStock
        ),
        errorLabel = "registrar suministro"
    )

    suspend fun updateInventoryQty(compositeId: Int, newQty: Int): Result<Unit> =
        http.patchUnit(
            path = InventoryIdCodec.stockEndpoint(compositeId),
            body = AdjustStockRequestDto(newQuantity = newQty.coerceAtLeast(0).toDouble()),
            errorLabel = "actualizar stock"
        )

    suspend fun updateFeed(
        feedId: Int,
        brand: String,
        proteinPercentage: Double?,
        pelletSizeMm: Double?,
        stockKg: Double?,
        minimumStockKg: Double?
    ): Result<Unit> = http.putUnit(
        path = InventoryIdCodec.feedEndpoint(feedId),
        body = CreateFeedRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            brand = brand,
            proteinPercentage = proteinPercentage,
            pelletSizeMm = pelletSizeMm,
            stockKg = stockKg,
            minimumStockKg = minimumStockKg
        ),
        errorLabel = "actualizar alimento"
    )

    suspend fun updateSupply(
        supplyBackendId: Int,
        name: String,
        category: String?,
        quantity: Double,
        unit: String,
        minimumStock: Double?
    ): Result<Unit> = http.putUnit(
        path = InventoryIdCodec.supplyEndpoint(supplyBackendId),
        body = CreateSupplyRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            name = name,
            category = category,
            quantity = quantity,
            unit = unit,
            minimumStock = minimumStock
        ),
        errorLabel = "actualizar suministro"
    )
}
