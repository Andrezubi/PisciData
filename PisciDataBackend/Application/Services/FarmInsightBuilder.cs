namespace PisciDataBackend.Application.Services
{
    internal static class FarmInsightBuilder
    {
        public static string Build(
            int activeCycles,
            decimal mortalityRate,
            int lowStockAlerts,
            int pendingTasks,
            decimal? latestOxygen,
            decimal? fcr)
        {
            if (activeCycles == 0)
                return "Aún no hay ciclos productivos activos en esta granja. Registra una siembra en Base de Datos para comenzar a medir biomasa y rendimiento.";

            if (latestOxygen.HasValue && latestOxygen.Value < AquacultureThresholds.OxygenOptimalMinMgL)
                return $"Atención: el último registro de oxígeno disuelto ({latestOxygen.Value:0.0} mg/L) está por debajo del rango óptimo. Revisa la aireación y evita sobrealimentar.";

            if (lowStockAlerts > 0)
                return $"Tienes {lowStockAlerts} alerta(s) de stock bajo en inventario y {pendingTasks} tarea(s) pendiente(s). Planifica reposición de alimento para no interrumpir raciones.";

            if (mortalityRate > AquacultureThresholds.MortalityWarningPercent)
                return $"La mortalidad acumulada ({mortalityRate:0.0}%) supera el umbral recomendado del {AquacultureThresholds.MortalityWarningPercent:0}%. Conviene revisar calidad de agua y realizar una biometría de control.";

            var fcrText = fcr.HasValue ? $" con un FCR estimado de {fcr.Value:0.00}" : string.Empty;
            return $"Buen ritmo productivo: {activeCycles} ciclo(s) activo(s) con mortalidad controlada ({mortalityRate:0.0}%){fcrText}. Mantén las raciones y controles al día.";
        }
    }
}
