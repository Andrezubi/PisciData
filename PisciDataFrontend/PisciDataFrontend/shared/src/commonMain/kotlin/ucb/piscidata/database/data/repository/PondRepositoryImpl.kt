package ucb.piscidata.database.data.repository

import ucb.piscidata.database.data.service.PondService
import ucb.piscidata.database.domain.model.Pond
import ucb.piscidata.database.domain.repository.PondRepository

class PondRepositoryImpl(
    private val service: PondService
) : PondRepository {
    override suspend fun getPonds(): Result<List<Pond>> = service.getPonds()
    override suspend fun createPond(code: String, name: String?, shape: String?, width: Double?, length: Double?, diameter: Double?, depth: Double?, area: Double?, description: String?): Result<Unit> =
        service.createPond(code, name, shape, width, length, diameter, depth, area, description)
    override suspend fun updatePond(id: Int, code: String, name: String?, shape: String?, depth: Double?, area: Double?): Result<Unit> =
        service.updatePond(id, code, name, shape, depth, area)
    override suspend fun deletePond(id: Int): Result<Unit> = service.deletePond(id)
}
