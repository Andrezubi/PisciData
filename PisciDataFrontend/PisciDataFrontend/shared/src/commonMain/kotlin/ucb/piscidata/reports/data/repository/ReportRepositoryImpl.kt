package ucb.piscidata.reports.data.repository

import ucb.piscidata.reports.data.dto.FarmReportDto
import ucb.piscidata.reports.data.service.ReportService
import ucb.piscidata.reports.domain.repository.ReportRepository

class ReportRepositoryImpl(
    private val service: ReportService
) : ReportRepository {
    override suspend fun getFarmReport(farmId: Int): Result<FarmReportDto> =
        service.getFarmReport(farmId)
}

