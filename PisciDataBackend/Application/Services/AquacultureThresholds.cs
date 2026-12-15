namespace PisciDataBackend.Application.Services
{
    /// <summary>
    /// Umbrales acuícolas de referencia para alertas inteligentes y gráficas.
    /// Evita números mágicos dispersos en servicios de reportes.
    /// </summary>
    public static class AquacultureThresholds
    {
        public const decimal OxygenCriticalMinMgL = 3.5m;
        public const decimal OxygenOptimalMinMgL = 4.5m;

        public const decimal PhOptimalMin = 6.5m;
        public const decimal PhOptimalMax = 8.5m;

        public const decimal TempOptimalMinC = 22.0m;
        public const decimal TempOptimalMaxC = 32.0m;

        public const decimal MortalityWarningPercent = 5.0m;
        public const decimal MortalityCriticalPercent = 10.0m;

        public const int MaxHistoryPoints = 12;
    }
}

