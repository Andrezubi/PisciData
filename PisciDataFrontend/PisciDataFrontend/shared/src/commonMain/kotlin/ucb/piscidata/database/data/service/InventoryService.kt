package ucb.piscidata.database.data.service

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.koin.mp.KoinPlatform
import ucb.piscidata.data.remote.ApiClient
import ucb.piscidata.data.remote.RemoteBackendConfig
import ucb.piscidata.database.data.dto.*
import ucb.piscidata.database.data.mapper.toModel
import ucb.piscidata.database.domain.model.InvItem
import ucb.piscidata.session.SessionManager

class InventoryService {
    private val client = ApiClient.client
    private val sessionManager: SessionManager by lazy { KoinPlatform.getKoin().get() }

    suspend fun getInventory(): Result<List<InvItem>> {
        val items = mutableListOf<InvItem>()
        fetchList<FeedResponseDto>(InventoryIdCodec.FEEDS_ENDPOINT)?.let { feeds ->
            items.addAll(feeds.map { it.toModel() })
        }
        fetchList<SupplyResponseDto>(InventoryIdCodec.SUPPLIES_ENDPOINT)?.let { supplies ->
            items.addAll(supplies.map { it.toModel() })
        }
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
    ): Result<Unit> = postJson(
        path = InventoryIdCodec.FEEDS_ENDPOINT,
        payload = CreateFeedRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            brand = brand,
            productName = productName,
            phase = phase,
            proteinPercentage = proteinPercentage,
            pelletSizeMm = pelletSizeMm,
            stockKg = stockKg,
            minimumStockKg = minimumStockKg
        )
    )

    suspend fun createSupply(
        name: String,
        category: String?,
        quantity: Double,
        unit: String,
        minimumStock: Double?
    ): Result<Unit> = postJson(
        path = InventoryIdCodec.SUPPLIES_ENDPOINT,
        payload = CreateSupplyRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            name = name,
            category = category,
            quantity = quantity,
            unit = unit,
            minimumStock = minimumStock
        )
    )

    suspend fun updateInventoryQty(compositeId: Int, newQty: Int): Result<Unit> {
        val dto = AdjustStockRequestDto(newQuantity = newQty.coerceAtLeast(0).toDouble())
        return mutateWithFallback(
            path = InventoryIdCodec.stockEndpoint(compositeId),
            errorLabel = "actualizar stock"
        ) { url, token ->
            client.patch(url) {
                contentType(ContentType.Application.Json)
                if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                setBody(dto)
            }
        }
    }

    suspend fun updateFeed(
        feedId: Int,
        brand: String,
        proteinPercentage: Double?,
        pelletSizeMm: Double?,
        stockKg: Double?,
        minimumStockKg: Double?
    ): Result<Unit> {
        val dto = CreateFeedRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            brand = brand,
            proteinPercentage = proteinPercentage,
            pelletSizeMm = pelletSizeMm,
            stockKg = stockKg,
            minimumStockKg = minimumStockKg
        )
        return mutateWithFallback(
            path = InventoryIdCodec.feedEndpoint(feedId),
            errorLabel = "actualizar alimento"
        ) { url, token ->
            client.put(url) {
                contentType(ContentType.Application.Json)
                if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                setBody(dto)
            }
        }
    }

    suspend fun updateSupply(
        supplyBackendId: Int,
        name: String,
        category: String?,
        quantity: Double,
        unit: String,
        minimumStock: Double?
    ): Result<Unit> {
        val dto = CreateSupplyRequestDto(
            farmId = sessionManager.selectedFarmId.value,
            name = name,
            category = category,
            quantity = quantity,
            unit = unit,
            minimumStock = minimumStock
        )
        return mutateWithFallback(
            path = InventoryIdCodec.supplyEndpoint(supplyBackendId),
            errorLabel = "actualizar suministro"
        ) { url, token ->
            client.put(url) {
                contentType(ContentType.Application.Json)
                if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                setBody(dto)
            }
        }
    }

    private suspend inline fun <reified T> fetchList(path: String): List<T>? {
        val token = sessionManager.token.value
        for (url in RemoteBackendConfig.urlsFor(path)) {
            try {
                val response = client.get(url) {
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                }
                if (response.status.value in 200..299) return response.body()
            } catch (_: Exception) {}
        }
        return null
    }

    private suspend inline fun <reified T> postJson(path: String, payload: T): Result<Unit> {
        val token = sessionManager.token.value
        for (url in RemoteBackendConfig.urlsFor(path)) {
            try {
                val response = client.post(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    setBody(payload)
                }
                if (response.status.value in 200..299) return Result.success(Unit)
            } catch (_: Exception) {}
        }
        return Result.success(Unit)
    }

    private suspend fun mutateWithFallback(
        path: String,
        errorLabel: String,
        request: suspend (url: String, token: String?) -> io.ktor.client.statement.HttpResponse
    ): Result<Unit> {
        val token = sessionManager.token.value
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor(path)) {
            try {
                val response = request(url, token)
                if (response.status.value in 200..299) return Result.success(Unit)
                if (response.status.value in 400..499) {
                    return Result.failure(Exception("Error al $errorLabel (HTTP ${response.status.value})"))
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo $errorLabel"))
    }
}
