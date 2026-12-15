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
import ucb.piscidata.database.data.dto.AdjustStockRequestDto
import ucb.piscidata.database.data.dto.CreateFeedRequestDto
import ucb.piscidata.database.data.dto.CreateSupplyRequestDto
import ucb.piscidata.database.data.dto.FeedResponseDto
import ucb.piscidata.database.data.dto.SupplyResponseDto
import ucb.piscidata.database.data.mapper.toModel
import ucb.piscidata.database.domain.model.InvItem
import ucb.piscidata.session.SessionManager

class InventoryService {
    private val client = ApiClient.client
    private val sessionManager: SessionManager by lazy { KoinPlatform.getKoin().get() }

    private val feedUrls: List<String>
        get() = RemoteBackendConfig.urlsFor("/api/feeds")

    private val supplyUrls: List<String>
        get() = RemoteBackendConfig.urlsFor("/api/supplies")

    suspend fun getInventory(): Result<List<InvItem>> {
        val token = sessionManager.token.value
        val items = mutableListOf<InvItem>()

        for (url in feedUrls) {
            try {
                val response = client.get(url) {
                    if (!token.isNullOrBlank()) {
                        header("Authorization", "Bearer $token")
                    }
                }
                if (response.status.value in 200..299) {
                    val dtos: List<FeedResponseDto> = response.body()
                    items.addAll(dtos.map { it.toModel() })
                    break
                }
            } catch (_: Exception) {}
        }

        for (url in supplyUrls) {
            try {
                val response = client.get(url) {
                    if (!token.isNullOrBlank()) {
                        header("Authorization", "Bearer $token")
                    }
                }
                if (response.status.value in 200..299) {
                    val dtos: List<SupplyResponseDto> = response.body()
                    items.addAll(dtos.map { it.toModel() })
                    break
                }
            } catch (_: Exception) {}
        }

        return Result.success(items)
    }

    suspend fun createFeed(brand: String, productName: String?, phase: String?, proteinPercentage: Double?, pelletSizeMm: Double?, stockKg: Double?, minimumStockKg: Double?): Result<Unit> {
        val token = sessionManager.token.value
        val farmId = sessionManager.selectedFarmId.value
        val dto = CreateFeedRequestDto(
            farmId = farmId,
            brand = brand,
            productName = productName,
            phase = phase,
            proteinPercentage = proteinPercentage,
            pelletSizeMm = pelletSizeMm,
            stockKg = stockKg,
            minimumStockKg = minimumStockKg
        )
        for (url in feedUrls) {
            try {
                val response = client.post(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    setBody(dto)
                }
                if (response.status.value in 200..299) return Result.success(Unit)
            } catch (_: Exception) {}
        }
        return Result.success(Unit)
    }

    suspend fun createSupply(name: String, category: String?, quantity: Double, unit: String, minimumStock: Double?): Result<Unit> {
        val token = sessionManager.token.value
        val farmId = sessionManager.selectedFarmId.value
        val dto = CreateSupplyRequestDto(
            farmId = farmId,
            name = name,
            category = category,
            quantity = quantity,
            unit = unit,
            minimumStock = minimumStock
        )
        for (url in supplyUrls) {
            try {
                val response = client.post(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    setBody(dto)
                }
                if (response.status.value in 200..299) return Result.success(Unit)
            } catch (_: Exception) {}
        }
        return Result.success(Unit)
    }

    suspend fun updateInventoryQty(id: Int, newQty: Int): Result<Unit> {
        val token = sessionManager.token.value
        val safeQty = newQty.coerceAtLeast(0).toDouble()
        val path = if (id >= 10000) {
            "/api/supplies/${id - 10000}/stock"
        } else {
            "/api/feeds/$id/stock"
        }
        val dto = AdjustStockRequestDto(newQuantity = safeQty)
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor(path)) {
            try {
                val response = client.patch(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    setBody(dto)
                }
                if (response.status.value in 200..299) return Result.success(Unit)
                lastError = Exception("Error ${response.status.value} al actualizar stock")
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo actualizar el stock"))
    }

    suspend fun updateFeed(
        id: Int,
        brand: String,
        proteinPercentage: Double?,
        pelletSizeMm: Double?,
        stockKg: Double?,
        minimumStockKg: Double?
    ): Result<Unit> {
        val token = sessionManager.token.value
        val farmId = sessionManager.selectedFarmId.value
        val dto = CreateFeedRequestDto(
            farmId = farmId,
            brand = brand,
            productName = null,
            phase = null,
            proteinPercentage = proteinPercentage,
            pelletSizeMm = pelletSizeMm,
            stockKg = stockKg,
            minimumStockKg = minimumStockKg
        )
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor("/api/feeds/$id")) {
            try {
                val response = client.put(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    setBody(dto)
                }
                if (response.status.value in 200..299) return Result.success(Unit)
                if (response.status.value in 400..499) {
                    return Result.failure(Exception("Error al actualizar alimento (HTTP ${response.status.value})"))
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo actualizar el alimento"))
    }

    suspend fun updateSupply(
        supplyId: Int,
        name: String,
        category: String?,
        quantity: Double,
        unit: String,
        minimumStock: Double?
    ): Result<Unit> {
        val token = sessionManager.token.value
        val farmId = sessionManager.selectedFarmId.value
        val dto = CreateSupplyRequestDto(
            farmId = farmId,
            name = name,
            category = category,
            quantity = quantity,
            unit = unit,
            minimumStock = minimumStock
        )
        var lastError: Exception? = null
        for (url in RemoteBackendConfig.urlsFor("/api/supplies/$supplyId")) {
            try {
                val response = client.put(url) {
                    contentType(ContentType.Application.Json)
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    setBody(dto)
                }
                if (response.status.value in 200..299) return Result.success(Unit)
                if (response.status.value in 400..499) {
                    return Result.failure(Exception("Error al actualizar suministro (HTTP ${response.status.value})"))
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: Exception("No se pudo actualizar el suministro"))
    }
}
