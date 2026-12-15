package ucb.piscidata.reports.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.piscidata.reports.data.dto.FarmAlertDto
import ucb.piscidata.reports.data.dto.FarmReportDto
import ucb.piscidata.reports.domain.model.AquacultureThresholds
import ucb.piscidata.reports.domain.usecase.GetFarmReportUseCase
import ucb.piscidata.session.SessionManager

data class ReportsState(
    val report: FarmReportDto? = null,
    val resolvedAlerts: List<FarmAlertDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ReportsViewModel(
    private val getFarmReportUseCase: GetFarmReportUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(ReportsState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.selectedFarmId,
                sessionManager.farmDataVersion,
                sessionManager.aiMutationVersion
            ) { farmId, _, _ -> farmId }.collectLatest { farmId ->
                if (farmId > 0) loadReport(farmId)
            }
        }
    }

    fun refresh() {
        val farmId = sessionManager.selectedFarmId.value
        if (farmId > 0) loadReport(farmId)
    }

    private fun loadReport(farmId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getFarmReportUseCase(farmId)
                .onSuccess { dto ->
                    _state.update {
                        it.copy(
                            report = dto,
                            resolvedAlerts = AquacultureThresholds.resolveAlerts(dto),
                            isLoading = false,
                            error = null
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "No se pudieron obtener los reportes"
                        )
                    }
                }
        }
    }
}
