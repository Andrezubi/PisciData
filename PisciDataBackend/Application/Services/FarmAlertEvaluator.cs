using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;

namespace PisciDataBackend.Application.Services
{
    public static class FarmAlertEvaluator
    {
        public const string SeverityCritical = "CRITICAL";
        public const string SeverityWarning = "WARNING";

        public const string CategoryWater = "WATER";
        public const string CategoryMortality = "MORTALITY";
        public const string CategoryInventory = "INVENTORY";

        public static List<FarmAlertDto> Evaluate(
            Waterquality? latestWater,
            decimal mortalityRatePercent,
            int totalMortalityCount,
            IReadOnlyCollection<Feed> feeds,
            IReadOnlyCollection<Supply> supplies)
        {
            var alerts = new List<FarmAlertDto>();

            EvaluateWaterAlerts(latestWater, alerts);
            EvaluateMortalityAlerts(mortalityRatePercent, totalMortalityCount, alerts);
            EvaluateInventoryAlerts(feeds, supplies, alerts);

            return alerts
                .OrderByDescending(a => a.Severity == SeverityCritical)
                .ToList();
        }

        private static void EvaluateWaterAlerts(Waterquality? water, List<FarmAlertDto> alerts)
        {
            if (water == null) return;

            if (water.DissolvedOxygen.HasValue && water.DissolvedOxygen.Value < AquacultureThresholds.OxygenOptimalMinMgL)
            {
                var isCritical = water.DissolvedOxygen.Value < AquacultureThresholds.OxygenCriticalMinMgL;
                alerts.Add(new FarmAlertDto
                {
                    Category = CategoryWater,
                    Severity = isCritical ? SeverityCritical : SeverityWarning,
                    Title = isCritical ? "Oxígeno disuelto crítico" : "Oxígeno disuelto bajo",
                    Message = $"Última lectura: {water.DissolvedOxygen.Value:0.0} mg/L (óptimo ≥ {AquacultureThresholds.OxygenOptimalMinMgL:0.0} mg/L).",
                    Recommendation = "Activa aireación de inmediato y reduce o suspende la ración temporalmente."
                });
            }

            if (water.Ph.HasValue && (water.Ph.Value < AquacultureThresholds.PhOptimalMin || water.Ph.Value > AquacultureThresholds.PhOptimalMax))
            {
                alerts.Add(new FarmAlertDto
                {
                    Category = CategoryWater,
                    Severity = SeverityWarning,
                    Title = "pH fuera de rango óptimo",
                    Message = $"Última lectura: pH {water.Ph.Value:0.0} (rango seguro {AquacultureThresholds.PhOptimalMin:0.0}–{AquacultureThresholds.PhOptimalMax:0.0}).",
                    Recommendation = "Evalúa recambio parcial de agua o corrección controlada con cal agrícola."
                });
            }

            if (water.TemperatureC.HasValue && (water.TemperatureC.Value < AquacultureThresholds.TempOptimalMinC || water.TemperatureC.Value > AquacultureThresholds.TempOptimalMaxC))
            {
                alerts.Add(new FarmAlertDto
                {
                    Category = CategoryWater,
                    Severity = SeverityWarning,
                    Title = "Temperatura fuera de rango",
                    Message = $"Última lectura: {water.TemperatureC.Value:0.0} °C (rango óptimo {AquacultureThresholds.TempOptimalMinC:0.0}–{AquacultureThresholds.TempOptimalMaxC:0.0} °C).",
                    Recommendation = "Ajusta la tasa de alimentación y monitorea el oxígeno disuelto."
                });
            }
        }

        private static void EvaluateMortalityAlerts(decimal mortalityRatePercent, int totalMortalityCount, List<FarmAlertDto> alerts)
        {
            if (mortalityRatePercent <= AquacultureThresholds.MortalityWarningPercent) return;

            var isCritical = mortalityRatePercent >= AquacultureThresholds.MortalityCriticalPercent;
            alerts.Add(new FarmAlertDto
            {
                Category = CategoryMortality,
                Severity = isCritical ? SeverityCritical : SeverityWarning,
                Title = isCritical ? "Mortalidad crítica detectada" : "Mortalidad elevada",
                Message = $"Tasa acumulada de {mortalityRatePercent:0.0}% ({totalMortalityCount} bajas registradas).",
                Recommendation = "Inspecciona calidad de agua, realiza biometría y revisa signos sanitarios."
            });
        }

        private static void EvaluateInventoryAlerts(
            IReadOnlyCollection<Feed> feeds,
            IReadOnlyCollection<Supply> supplies,
            List<FarmAlertDto> alerts)
        {
            foreach (var feed in feeds.Where(f => f.MinimumStockKg.HasValue && (f.StockKg ?? 0m) <= f.MinimumStockKg.Value))
            {
                var current = feed.StockKg ?? 0m;
                alerts.Add(new FarmAlertDto
                {
                    Category = CategoryInventory,
                    Severity = current <= 0m ? SeverityCritical : SeverityWarning,
                    Title = $"Stock bajo: {feed.Brand} {feed.ProductName}".Trim(),
                    Message = $"Disponible: {current:0.0} kg (mínimo: {feed.MinimumStockKg!.Value:0.0} kg).",
                    Recommendation = "Programa reposición de alimento para no interrumpir las raciones."
                });
            }

            foreach (var supply in supplies.Where(s => s.MinimumStock.HasValue && s.Quantity <= s.MinimumStock.Value))
            {
                alerts.Add(new FarmAlertDto
                {
                    Category = CategoryInventory,
                    Severity = supply.Quantity <= 0m ? SeverityCritical : SeverityWarning,
                    Title = $"Stock bajo: {supply.Name}",
                    Message = $"Disponible: {supply.Quantity:0.0} {supply.Unit} (mínimo: {supply.MinimumStock!.Value:0.0} {supply.Unit}).",
                    Recommendation = "Reabastece este insumo antes de la próxima aplicación."
                });
            }
        }
    }
}

