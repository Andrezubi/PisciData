package ucb.piscidata.reports.data.service

import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.reports.data.dto.FarmReportDto

class ReportService(
    private val http: RemoteHttpExecutor
) {
    suspend fun getFarmReport(farmId: Int): Result<FarmReportDto> {
        if (farmId <= 0) {
            return Result.failure(Exception("Selecciona una granja para ver sus reportes."))
        }
        return http.get("/api/reports/farm/$farmId", "cargar reportes")
    }
}
