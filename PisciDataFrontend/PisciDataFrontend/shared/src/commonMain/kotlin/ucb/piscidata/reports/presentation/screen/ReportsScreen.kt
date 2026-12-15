package ucb.piscidata.reports.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import ucb.piscidata.reports.presentation.components.ActiveCyclesSection
import ucb.piscidata.reports.presentation.components.BiomassHeroCard
import ucb.piscidata.reports.presentation.components.DiagnosticBannerCard
import ucb.piscidata.reports.presentation.components.GrowthChartCard
import ucb.piscidata.reports.presentation.components.ReportKpiGrid
import ucb.piscidata.reports.presentation.components.SmartAlertsCard
import ucb.piscidata.reports.presentation.components.WaterQualityChartCard
import ucb.piscidata.reports.presentation.viewmodel.ReportsViewModel
import ucb.piscidata.session.SessionManager
import ucb.piscidata.ui.components.FarmSelectorHeader
import ucb.piscidata.ui.components.RefreshIcon
import ucb.piscidata.ui.theme.PisciColors

private const val ENTRY_ANIMATION_MS = 280

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = koinViewModel(),
    sessionManager: SessionManager = koinInject()
) {
    val state by viewModel.state.collectAsState()
    val farms by sessionManager.farms.collectAsState()
    val selectedFarmId by sessionManager.selectedFarmId.collectAsState()

    LaunchedEffect(Unit) { viewModel.refresh() }

    Column(modifier = Modifier.fillMaxSize().background(PisciColors.CanvasBackground)) {
        FarmSelectorHeader(
            farms = farms,
            selectedFarmId = selectedFarmId,
            onSelectFarm = { sessionManager.selectFarm(it) },
            subtitle = "Indicadores en tiempo real",
            trailingActions = {
                Surface(
                    onClick = { viewModel.refresh() },
                    color = PisciColors.SurfaceMuted,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, PisciColors.BorderHairline),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        RefreshIcon(color = PisciColors.SlateSecondary, modifier = Modifier.size(17.dp))
                    }
                }
            }
        )

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.fillMaxSize().weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val report = state.report
                val errorMessage = state.error
                when {
                    state.isLoading && report == null -> {
                        Box(modifier = Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PisciColors.BrandBlue)
                        }
                    }
                    errorMessage != null && report == null -> {
                        Surface(
                            color = PisciColors.DangerSoft,
                            border = BorderStroke(1.dp, PisciColors.DangerBorder),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("No se pudo cargar el reporte", fontWeight = FontWeight.Bold, color = PisciColors.DangerInk)
                                Text(errorMessage, fontSize = 12.sp, color = PisciColors.SlateMuted)
                            }
                        }
                    }
                    report != null -> {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(ENTRY_ANIMATION_MS)) + slideInVertically(tween(ENTRY_ANIMATION_MS)) { it / 14 }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                BiomassHeroCard(report)
                                SmartAlertsCard(alerts = state.resolvedAlerts)
                                ReportKpiGrid(report)
                                WaterQualityChartCard(
                                    history = report.waterQualityHistory,
                                    latestOxygen = report.latestOxygenMgL,
                                    latestPh = report.latestPh,
                                    latestTemp = report.latestTemperatureC
                                )
                                GrowthChartCard(history = report.growthHistory)
                                DiagnosticBannerCard(insightMessage = report.insightMessage)
                                ActiveCyclesSection(activeCycles = report.activeCycles)
                            }
                        }
                    }
                }
            }
        }
    }
}
