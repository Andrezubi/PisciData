package ucb.piscidata.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.piscidata.profile.data.dto.CreateSpeciesRequestDto
import ucb.piscidata.profile.data.dto.CreateTeamMemberRequestDto
import ucb.piscidata.profile.data.dto.SpeciesDetailDto
import ucb.piscidata.profile.data.dto.TeamMemberDto
import ucb.piscidata.profile.data.service.SpeciesCatalogService
import ucb.piscidata.profile.data.service.UserAccessService
import ucb.piscidata.session.SessionManager

data class AdminCatalogState(
    val team: List<TeamMemberDto> = emptyList(),
    val species: List<SpeciesDetailDto> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

class AdminCatalogViewModel(
    private val userAccessService: UserAccessService,
    private val speciesService: SpeciesCatalogService,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(AdminCatalogState())
    val state = _state.asStateFlow()

    fun loadAll() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            userAccessService.getTeam().onSuccess { list -> _state.update { it.copy(team = list) } }
            speciesService.getAll().onSuccess { list -> _state.update { it.copy(species = list) } }
            _state.update { it.copy(isLoading = false) }
        }
    }

    fun recoverPassword(phone: String, firstName: String, newPassword: String, onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = userAccessService.recoverPassword(phone, firstName, newPassword)
            onDone(res)
        }
    }

    fun addTeamMember(request: CreateTeamMemberRequestDto) {
        viewModelScope.launch {
            _state.update { it.copy(error = null, message = null) }
            userAccessService.createTeamMember(request).fold(
                onSuccess = {
                    loadAll()
                    _state.update { it.copy(message = "Usuario agregado al equipo") }
                },
                onFailure = { err -> _state.update { it.copy(error = err.message) } }
            )
        }
    }

    fun changeMemberRole(userId: Int, role: String) {
        viewModelScope.launch {
            userAccessService.updateRole(userId, role).fold(
                onSuccess = {
                    loadAll()
                    _state.update { it.copy(message = "Rol actualizado a $role") }
                },
                onFailure = { err -> _state.update { it.copy(error = err.message) } }
            )
        }
    }

    fun toggleMemberStatus(userId: Int, newActive: Boolean) {
        viewModelScope.launch {
            userAccessService.updateStatus(userId, newActive).fold(
                onSuccess = {
                    loadAll()
                    _state.update { it.copy(message = if (newActive) "Usuario activado" else "Usuario desactivado") }
                },
                onFailure = { err -> _state.update { it.copy(error = err.message) } }
            )
        }
    }

    fun addSpecies(request: CreateSpeciesRequestDto) {
        viewModelScope.launch {
            _state.update { it.copy(error = null, message = null) }
            speciesService.create(request).fold(
                onSuccess = {
                    loadAll()
                    sessionManager.notifyFarmDataChanged()
                    _state.update { it.copy(message = "Especie registrada correctamente") }
                },
                onFailure = { err -> _state.update { it.copy(error = err.message) } }
            )
        }
    }
}

