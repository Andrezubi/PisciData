using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;

namespace PisciDataBackend.Application.Services
{
    /// <summary>
    /// Cálculos puros de KPIs, biomasa, FCR, series históricas y diagnóstico de granja.
    /// </summary>
    internal static class FarmReportCalculator
    {
        private const decimal GramsPerKilogram = 1000m;

        public static FarmReportDto BuildReport(
            Farm farm,
            IReadOnlyCollection<Pond> ponds,
            IReadOnlyCollection<Productioncycle> allCycles,
            IReadOnlyCollection<Biometric> biometricsDesc,
            IReadOnlyCollection<Mortality> mortalities,
            IReadOnlyCollection<Harvest> harvests,
            IReadOnlyCollection<Feeding> feedings,
            IReadOnlyCollection<Feed> feeds,
            IReadOnlyCollection<Supply> supplies,
            IReadOnlyCollection<Domain.Models.Task> tasks,
            IReadOnlyCollection<Waterquality> waterHistoryDesc)
        {
            var activeCycles = allCycles.Where(c => c.EndDate == null).ToList();
            var completedCyclesCount = allCycles.Count(c => c.EndDate != null);
            var pondCodeByCycleId = activeCycles.ToDictionary(c => c.Id, c => c.Pond?.Code ?? $"E-{c.PondId}");

            var totalInitialFish = activeCycles.Sum(c => c.InitialFishCount ?? 0);
            var totalMortality = mortalities.Sum(m => m.DeadFishCount);
            var totalHarvested = harvests.Sum(h => h.FishCount);
            var totalActiveFish = Math.Max(0, totalInitialFish - totalMortality - totalHarvested);
            var mortalityRate = totalInitialFish > 0
                ? Math.Round((decimal)totalMortality / totalInitialFish * 100m, 2)
                : 0m;

            var (cyclePerformances, totalBiomassKg, totalInitialBiomassKg) =
                ComputeCyclePerformances(activeCycles, biometricsDesc, mortalities, harvests);

            var totalFeedKg = Math.Round(feedings.Sum(f => f.QuantityKg), 2);
            var biomassGainKg = totalBiomassKg - totalInitialBiomassKg;
            decimal? estimatedFcr = totalFeedKg > 0 && biomassGainKg > 0
                ? Math.Round(totalFeedKg / biomassGainKg, 2)
                : null;

            var lowStockAlerts = feeds.Count(f => f.MinimumStockKg.HasValue && (f.StockKg ?? 0m) <= f.MinimumStockKg.Value)
                + supplies.Count(s => s.MinimumStock.HasValue && s.Quantity <= s.MinimumStock.Value);

            var pendingTasks = tasks.Count(t => !t.Completed);
            var completedTasks = tasks.Count(t => t.Completed);
            var latestWater = waterHistoryDesc.FirstOrDefault();

            var alerts = FarmAlertEvaluator.Evaluate(latestWater, mortalityRate, totalMortality, feeds, supplies);
            var insight = FarmInsightBuilder.Build(activeCycles.Count, mortalityRate, lowStockAlerts, pendingTasks, latestWater?.DissolvedOxygen, estimatedFcr);

            return new FarmReportDto
            {
                FarmId = farm.Id,
                FarmName = farm.Name,
                ActiveCyclesCount = activeCycles.Count,
                CompletedCyclesCount = completedCyclesCount,
                TotalPondsCount = ponds.Count,
                TotalActiveFishCount = totalActiveFish,
                EstimatedBiomassKg = Math.Round(totalBiomassKg, 2),
                TotalFeedConsumedKg = totalFeedKg,
                TotalMortalityCount = totalMortality,
                MortalityRatePercent = mortalityRate,
                EstimatedFcr = estimatedFcr,
                LowStockAlertsCount = lowStockAlerts,
                PendingTasksCount = pendingTasks,
                CompletedTasksCount = completedTasks,
                LatestOxygenMgL = latestWater?.DissolvedOxygen,
                LatestPh = latestWater?.Ph,
                LatestTemperatureC = latestWater?.TemperatureC,
                InsightMessage = insight,
                ActiveCycles = cyclePerformances,
                Alerts = alerts,
                WaterQualityHistory = BuildWaterHistory(waterHistoryDesc, pondCodeByCycleId),
                GrowthHistory = BuildGrowthHistory(biometricsDesc, pondCodeByCycleId)
            };
        }

        private static (List<CyclePerformanceDto> Items, decimal TotalBiomass, decimal TotalInitialBiomass) ComputeCyclePerformances(
            IReadOnlyCollection<Productioncycle> activeCycles,
            IReadOnlyCollection<Biometric> biometricsDesc,
            IReadOnlyCollection<Mortality> mortalities,
            IReadOnlyCollection<Harvest> harvests)
        {
            decimal totalBiomass = 0m;
            decimal totalInitial = 0m;
            var items = new List<CyclePerformanceDto>();

            foreach (var cycle in activeCycles)
            {
                var latestBio = biometricsDesc.FirstOrDefault(b => b.ProductionCycleId == cycle.Id);
                var cycleDead = mortalities.Where(m => m.ProductionCycleId == cycle.Id).Sum(m => m.DeadFishCount);
                var cycleHarvested = harvests.Where(h => h.ProductionCycleId == cycle.Id).Sum(h => h.FishCount);
                var initialCount = cycle.InitialFishCount ?? 0;
                var aliveCount = Math.Max(0, initialCount - cycleDead - cycleHarvested);
                var initialWeightG = cycle.InitialAverageWeightGrams ?? 0m;
                var latestWeightG = latestBio?.AverageWeightGrams ?? initialWeightG;
                var cycleBiomassKg = latestBio?.BiomassKg ?? Math.Round(aliveCount * latestWeightG / GramsPerKilogram, 2);

                totalBiomass += cycleBiomassKg;
                totalInitial += Math.Round(initialCount * initialWeightG / GramsPerKilogram, 2);

                items.Add(new CyclePerformanceDto
                {
                    CycleId = cycle.Id,
                    PondCode = cycle.Pond?.Code ?? $"E-{cycle.PondId}",
                    PondName = cycle.Pond?.Name ?? "Estanque",
                    SpeciesName = cycle.Species?.CommonName ?? "Especie",
                    InitialFishCount = initialCount,
                    DeadFishCount = cycleDead,
                    LatestAverageWeightGrams = Math.Round(latestWeightG, 1),
                    EstimatedBiomassKg = Math.Round(cycleBiomassKg, 2),
                    HealthStatus = latestBio?.HealthStatus ?? "Sin biometría"
                });
            }

            return (items, totalBiomass, totalInitial);
        }

        private static List<WaterQualityPointDto> BuildWaterHistory(
            IReadOnlyCollection<Waterquality> waterHistoryDesc,
            Dictionary<int, string> pondCodeByCycleId) =>
            waterHistoryDesc
                .Reverse()
                .Select(w => new WaterQualityPointDto
                {
                    DateLabel = w.MeasurementDate.ToString("dd/MM"),
                    PondCode = pondCodeByCycleId.GetValueOrDefault(w.ProductionCycleId, "Estanque"),
                    OxygenMgL = w.DissolvedOxygen,
                    Ph = w.Ph,
                    TemperatureC = w.TemperatureC
                })
                .ToList();

        private static List<GrowthPointDto> BuildGrowthHistory(
            IReadOnlyCollection<Biometric> biometricsDesc,
            Dictionary<int, string> pondCodeByCycleId) =>
            biometricsDesc
                .Take(AquacultureThresholds.MaxHistoryPoints)
                .Reverse()
                .Select(b => new GrowthPointDto
                {
                    DateLabel = b.MeasurementDate.ToString("dd/MM"),
                    CycleId = b.ProductionCycleId,
                    PondCode = pondCodeByCycleId.GetValueOrDefault(b.ProductionCycleId, "Estanque"),
                    AverageWeightGrams = Math.Round(b.AverageWeightGrams ?? 0m, 1),
                    BiomassKg = Math.Round(b.BiomassKg ?? 0m, 2)
                })
                .ToList();
    }
}
