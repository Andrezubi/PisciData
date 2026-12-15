package ucb.piscidata.reports.domain.repository

import ucb.piscidata.reports.data.dto.FarmReportDto

interface ReportRepository {
    suspend fun getFarmReport(farmId: Int): Result<FarmReportDto>
}

