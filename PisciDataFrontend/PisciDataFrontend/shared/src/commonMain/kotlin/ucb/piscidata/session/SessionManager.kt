package ucb.piscidata.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ucb.piscidata.database.domain.model.FarmModel

class SessionManager {
    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    private val _farms = MutableStateFlow<List<FarmModel>>(emptyList())
    val farms: StateFlow<List<FarmModel>> = _farms.asStateFlow()

    private val _selectedFarmId = MutableStateFlow<Int>(1)
    val selectedFarmId: StateFlow<Int> = _selectedFarmId.asStateFlow()

    private val _biometricsIntervalDays = MutableStateFlow<Int>(15)
    val biometricsIntervalDays: StateFlow<Int> = _biometricsIntervalDays.asStateFlow()

    private val _waterMeasurementIntervalHours = MutableStateFlow<Int>(24)
    val waterMeasurementIntervalHours: StateFlow<Int> = _waterMeasurementIntervalHours.asStateFlow()

    // Señales reactivas para sincronización automática entre Chat IA, Granja, Tareas y Reportes
    private val _aiMutationVersion = MutableStateFlow(0L)
    val aiMutationVersion: StateFlow<Long> = _aiMutationVersion.asStateFlow()

    private val _farmDataVersion = MutableStateFlow(0L)
    val farmDataVersion: StateFlow<Long> = _farmDataVersion.asStateFlow()

    fun notifyAiDataChanged() {
        _aiMutationVersion.value = _aiMutationVersion.value + 1L
    }

    fun notifyFarmDataChanged() {
        _farmDataVersion.value = _farmDataVersion.value + 1L
    }

    fun setBiometricsIntervalDays(days: Int) {
        if (days > 0) _biometricsIntervalDays.value = days
    }

    fun setWaterMeasurementIntervalHours(hours: Int) {
        if (hours > 0) _waterMeasurementIntervalHours.value = hours
    }

    fun setToken(newToken: String?) {
        _token.value = newToken
    }

    fun getToken(): String? = _token.value

    fun clear() {
        _token.value = null
        _farms.value = emptyList()
    }

    fun setFarms(newFarms: List<FarmModel>) {
        _farms.value = newFarms
        if (newFarms.isNotEmpty() && !newFarms.any { it.id == _selectedFarmId.value }) {
            _selectedFarmId.value = newFarms.first().id
        }
    }

    fun selectFarm(farmId: Int) {
        _selectedFarmId.value = farmId
    }

    fun getSelectedFarmName(): String {
        return _farms.value.find { it.id == _selectedFarmId.value }?.name ?: "Piscigranja Principal"
    }
}
