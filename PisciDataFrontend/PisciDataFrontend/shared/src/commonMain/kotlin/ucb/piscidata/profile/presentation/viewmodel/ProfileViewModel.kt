package ucb.piscidata.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ucb.piscidata.database.domain.model.FarmModel
import ucb.piscidata.farm.domain.usecase.GetMyFarmsUseCase
import ucb.piscidata.farm.domain.usecase.UpdateFarmUseCase
import ucb.piscidata.profile.domain.usecase.GetUserProfileUseCase
import ucb.piscidata.profile.domain.usecase.UpdateUserProfileUseCase
import ucb.piscidata.session.SessionManager

class ProfileViewModel(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val getMyFarmsUseCase: GetMyFarmsUseCase,
    private val updateFarmUseCase: UpdateFarmUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ProfileEffect>()
    val effect = _effect.asSharedFlow()

    private var currentUserId: Int = 1

    fun emitEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.LoadProfile -> {
                currentUserId = event.userId
                loadProfile(event.userId)
                loadFarms()
            }
            ProfileEvent.ToggleEditMode -> toggleEditMode()
            is ProfileEvent.UpdateFirstName -> _state.update { it.copy(firstName = event.value, error = null) }
            is ProfileEvent.UpdateLastName -> _state.update { it.copy(lastName = event.value, error = null) }
            is ProfileEvent.UpdatePhone -> _state.update { it.copy(phone = event.value, error = null) }
            ProfileEvent.SaveProfile -> saveProfile()
            is ProfileEvent.UpdateFarm -> updateFarm(event)
        }
    }

    private fun toggleEditMode() {
        val current = _state.value
        if (current.editMode) {
            current.profile?.let { p ->
                _state.update { it.copy(firstName = p.firstName, lastName = p.lastName, phone = p.phone, role = p.role, editMode = false) }
            }
        } else {
            _state.update { it.copy(editMode = true, successMessage = null, error = null) }
        }
    }

    private fun loadProfile(userId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getUserProfileUseCase(userId).fold(
                onSuccess = { p ->
                    _state.update {
                        it.copy(
                            profile = p, firstName = p.firstName, lastName = p.lastName,
                            phone = p.phone, role = p.role, createdAt = p.createdAt, isLoading = false
                        )
                    }
                },
                onFailure = { ex ->
                    _state.update { it.copy(isLoading = false, error = ex.message ?: "Error al cargar perfil") }
                }
            )
        }
    }

    private fun loadFarms() {
        viewModelScope.launch {
            getMyFarmsUseCase().onSuccess { farms ->
                _state.update { it.copy(farmsDetails = farms) }
                sessionManager.setFarms(farms.map { FarmModel(it.id, it.name) })
            }
        }
    }

    private fun saveProfile() {
        val s = _state.value
        if (s.firstName.isBlank() || s.lastName.isBlank() || s.phone.isBlank()) {
            _state.update { it.copy(error = "Nombre, apellido y teléfono son obligatorios") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            updateUserProfileUseCase(currentUserId, s.firstName, s.lastName, s.phone, s.role).fold(
                onSuccess = { p ->
                    _state.update {
                        it.copy(
                            profile = p, firstName = p.firstName, lastName = p.lastName,
                            phone = p.phone, role = p.role, editMode = false,
                            isLoading = false, successMessage = "Perfil actualizado correctamente"
                        )
                    }
                    _effect.emit(ProfileEffect.ShowToast("Perfil actualizado correctamente"))
                },
                onFailure = { ex ->
                    _state.update { it.copy(isLoading = false, error = ex.message ?: "Error al actualizar perfil") }
                }
            )
        }
    }

    private fun updateFarm(event: ProfileEvent.UpdateFarm) {
        val trimmedName = event.name.trim()
        if (trimmedName.isBlank()) {
            _state.update { it.copy(error = "El nombre de la piscigranja es obligatorio") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, successMessage = null) }
            updateFarmUseCase(
                farmId = event.farmId,
                ownerUserId = _state.value.profile?.id ?: currentUserId,
                name = trimmedName,
                description = event.description?.trim()?.takeIf { it.isNotBlank() },
                address = event.address?.trim()?.takeIf { it.isNotBlank() },
                latitude = event.latitude,
                longitude = event.longitude
            ).fold(
                onSuccess = { updated ->
                    val refreshed = _state.value.farmsDetails.map { if (it.id == updated.id) updated else it }
                    _state.update {
                        it.copy(
                            farmsDetails = refreshed,
                            isLoading = false,
                            successMessage = "Piscigranja actualizada correctamente"
                        )
                    }
                    sessionManager.setFarms(refreshed.map { FarmModel(it.id, it.name) })
                    sessionManager.notifyFarmDataChanged()
                    _effect.emit(ProfileEffect.ShowToast("Piscigranja actualizada"))
                },
                onFailure = { ex ->
                    _state.update { it.copy(isLoading = false, error = ex.message ?: "No se pudo actualizar la piscigranja") }
                }
            )
        }
    }
}
