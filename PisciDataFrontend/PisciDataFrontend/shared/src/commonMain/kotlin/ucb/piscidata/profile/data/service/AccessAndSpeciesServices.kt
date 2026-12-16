package ucb.piscidata.profile.data.service

import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.profile.data.dto.*

class UserAccessService(
    private val http: RemoteHttpExecutor
) {
    suspend fun recoverPassword(phone: String, firstName: String, newPassword: String): Result<Unit> =
        http.postUnit("/api/UserAccess/recover-password", RecoverPasswordRequestDto(phone, firstName, newPassword), "recuperar contraseña")

    suspend fun getTeam(): Result<List<TeamMemberDto>> =
        http.get("/api/UserAccess/team", "cargar equipo")

    suspend fun createTeamMember(request: CreateTeamMemberRequestDto): Result<Unit> =
        http.postUnit("/api/UserAccess/team", request, "crear miembro del equipo")

    suspend fun updateRole(userId: Int, role: String): Result<Unit> =
        http.patchUnit("/api/UserAccess/$userId/role", UpdateRoleRequestDto(role), "actualizar rol")

    suspend fun updateStatus(userId: Int, isActive: Boolean): Result<Unit> =
        http.patchUnit("/api/UserAccess/$userId/status", UpdateStatusRequestDto(isActive), "actualizar estado del usuario")
}

class SpeciesCatalogService(
    private val http: RemoteHttpExecutor
) {
    suspend fun getAll(): Result<List<SpeciesDetailDto>> =
        http.get("/api/Species", "cargar catálogo de especies")

    suspend fun create(request: CreateSpeciesRequestDto): Result<Unit> =
        http.postUnit("/api/Species", request, "registrar especie")
}

