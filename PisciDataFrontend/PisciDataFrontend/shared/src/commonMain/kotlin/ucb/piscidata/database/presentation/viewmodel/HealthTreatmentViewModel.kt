package ucb.piscidata.database.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ucb.piscidata.database.data.dto.CreateHealthTreatmentRequestDto
import ucb.piscidata.database.data.dto.HealthTreatmentDto
import ucb.piscidata.database.data.dto.UpdateHealthTreatmentRequestDto
import ucb.piscidata.database.domain.usecase.CreateHealthTreatmentUseCase
import ucb.piscidata.database.domain.usecase.DeleteHealthTreatmentUseCase
import ucb.piscidata.database.domain.usecase.GetHealthTreatmentsUseCase
import ucb.piscidata.database.domain.usecase.UpdateHealthTreatmentUseCase
import ucb.piscidata.session.SessionManager

data class HealthTreatmentState(
    val records: List<HealthTreatmentDto> = emptyList(),
    val statusFilter: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val feedbackMessage: String? = null
)

class HealthTreatmentViewModel(
    private val getUseCase: GetHealthTreatmentsUseCase,
    private val createUseCase: CreateHealthTreatmentUseCase,
    private val updateUseCase: UpdateHealthTreatmentUseCase,
    private val deleteUseCase: DeleteHealthTreatmentUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(HealthTreatmentState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.selectedFarmId,
                sessionManager.farmDataVersion,
                sessionManager.aiMutationVersion
            ) { farmId, _, _ -> farmId }.collectLatest { farmId ->
                if (farmId > 0) loadRecords(farmId)
            }
        }
    }

    fun setFilter(status: String?) {
        _state.update { it.copy(statusFilter = status) }
    }

    fun clearFeedback() {
        _state.update { it.copy(feedbackMessage = null, error = null) }
    }

    fun refresh() {
        val farmId = sessionManager.selectedFarmId.value
        if (farmId > 0) loadRecords(farmId)
    }

    fun createRecord(request: CreateHealthTreatmentRequestDto) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, feedbackMessage = null) }
            createUseCase(request).fold(
                onSuccess = {
                    sessionManager.notifyFarmDataChanged()
                    _state.update { it.copy(isLoading = false, feedbackMessage = "Evento sanitario registrado") }
                },
                onFailure = { err ->
                    _state.update { it.copy(isLoading = false, error = err.message ?: "No se pudo registrar") }
                }
            )
        }
    }

    fun updateRecord(id: Int, request: UpdateHealthTreatmentRequestDto) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, feedbackMessage = null) }
            updateUseCase(id, request).fold(
                onSuccess = {
                    sessionManager.notifyFarmDataChanged()
                    _state.update { it.copy(isLoading = false, feedbackMessage = "Evento sanitario actualizado") }
                },
                onFailure = { err ->
                    _state.update { it.copy(isLoading = false, error = err.message ?: "No se pudo actualizar") }
                }
            )
        }
    }

    fun deleteRecord(id: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, feedbackMessage = null) }
            deleteUseCase(id).fold(
                onSuccess = {
                    sessionManager.notifyFarmDataChanged()
                    _state.update { it.copy(isLoading = false, feedbackMessage = "Registro sanitario eliminado") }
                },
                onFailure = { err ->
                    _state.update { it.copy(isLoading = false, error = err.message ?: "No se pudo eliminar") }
                }
            )
        }
    }

    private fun loadRecords(farmId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getUseCase(farmId).fold(
                onSuccess = { list -> _state.update { it.copy(records = list, isLoading = false) } },
                onFailure = { err -> _state.update { it.copy(isLoading = false, error = err.message) } }
            )
        }
    }
}

