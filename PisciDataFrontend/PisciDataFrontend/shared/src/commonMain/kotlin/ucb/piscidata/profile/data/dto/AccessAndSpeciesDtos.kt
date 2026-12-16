package ucb.piscidata.profile.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecoverPasswordRequestDto(
    val phone: String,
    val firstName: String,
    val newPassword: String
)

@Serializable
data class TeamMemberDto(
    val id: Int = 0,
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val role: String = "Operador",
    val isActive: Boolean = true
)

@Serializable
data class CreateTeamMemberRequestDto(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val password: String,
    val role: String
)

@Serializable
data class UpdateRoleRequestDto(val role: String)

@Serializable
data class UpdateStatusRequestDto(val isActive: Boolean)

@Serializable
data class SpeciesDetailDto(
    val id: Int = 0,
    val commonName: String = "",
    val scientificName: String? = null,
    val description: String? = null
)

@Serializable
data class CreateSpeciesRequestDto(
    val commonName: String,
    val scientificName: String? = null,
    val description: String? = null
)

