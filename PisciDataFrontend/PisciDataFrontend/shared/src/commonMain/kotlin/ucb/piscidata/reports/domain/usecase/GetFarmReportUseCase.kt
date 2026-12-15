package ucb.piscidata.reports.domain.usecase

import ucb.piscidata.reports.data.dto.FarmReportDto
import ucb.piscidata.reports.domain.repository.ReportRepository

class GetFarmReportUseCase(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(farmId: Int): Result<FarmReportDto> =
        repository.getFarmReport(farmId)
}

