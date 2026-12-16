package ucb.piscidata.farm.data.service

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.farm.data.datasource.FarmRemoteDataSource
import ucb.piscidata.farm.data.dto.CreateFarmRequestDto
import ucb.piscidata.farm.data.dto.FarmDto
import ucb.piscidata.farm.data.dto.UpdateFarmRequestDto
import ucb.piscidata.farm.data.mapper.toModel
import ucb.piscidata.farm.domain.model.Farm

class FarmService(
    private val http: RemoteHttpExecutor
) : FarmRemoteDataSource {

    override suspend fun getMyFarms(): Result<List<Farm>> =
        http.get<List<FarmDto>>("/api/farms/my", "obtener granjas")
            .map { list -> list.map { it.toModel() } }

    override suspend fun createFarm(
        ownerUserId: Int,
        name: String,
        description: String?,
        address: String?,
        latitude: Double?,
        longitude: Double?
    ): Result<Farm> {
        val body = CreateFarmRequestDto(ownerUserId, name, description, address, latitude, longitude)
        return http.execute(
            path = "/api/farms",
            errorLabel = "registrar granja",
            onSuccess = { it.body<FarmDto>().toModel() }
        ) { url, token ->
            http.client.post(url) {
                with(http) { applyAuth(token) }
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        }
    }

    override suspend fun updateFarm(
        farmId: Int,
        ownerUserId: Int,
        name: String,
        description: String?,
        address: String?,
        latitude: Double?,
        longitude: Double?
    ): Result<Farm> {
        val body = UpdateFarmRequestDto(ownerUserId, name, description, address, latitude, longitude)
        return http.execute(
            path = "/api/farms/$farmId",
            errorLabel = "actualizar piscigranja",
            onSuccess = { it.body<FarmDto>().toModel() }
        ) { url, token ->
            http.client.put(url) {
                with(http) { applyAuth(token) }
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        }
    }
}
