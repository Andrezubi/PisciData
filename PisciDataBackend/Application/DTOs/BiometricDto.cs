namespace PisciDataBackend.Application.DTOs
{
    public class BiometricDto
    {
        public int Id { get; set; }
        public int ProductionCycleId { get; set; }
        public DateOnly MeasurementDate { get; set; }
        public decimal? AverageWeightGrams { get; set; }
        public decimal? BiomassKg { get; set; }
        public decimal? CalculatedFeedKg { get; set; }
        public string? HealthStatus { get; set; }
        public string? Observations { get; set; }
        public DateTime CreatedAt { get; set; }
        public DateTime? UpdatedAt { get; set; }
        public bool? IsActive { get; set; }
        public List<BiometricssampleDto> Samples { get; set; } = new();
    }

    public class CreateBiometricSampleInputDto
    {
        public decimal BucketWaterWeightKg { get; set; }
        public decimal BucketWithFishWeightKg { get; set; }
        public int FishCount { get; set; }
    }

    public class CreateBiometricDto
    {
        public int ProductionCycleId { get; set; }
        public DateOnly MeasurementDate { get; set; }
        public decimal? AverageWeightGrams { get; set; }
        public decimal? BiomassKg { get; set; }
        public decimal? CalculatedFeedKg { get; set; }
        public string? HealthStatus { get; set; }
        public string? Observations { get; set; }
        public List<CreateBiometricSampleInputDto>? Samples { get; set; }
    }

    public class FeedingByWeightRuleDto
    {
        public int? SpeciesId { get; set; }
        public decimal MinimumWeightGrams { get; set; }
        public decimal MaximumWeightGrams { get; set; }
        public decimal? FeedingRatePercentage { get; set; }
        public string? FeedPhase { get; set; }
        public int? DailyMeals { get; set; }
    }

    public class BiometricCycleContextDto
    {
        public int ProductionCycleId { get; set; }
        public string PondName { get; set; } = string.Empty;
        public int SpeciesId { get; set; }
        public string SpeciesName { get; set; } = string.Empty;
        public int InitialFishCount { get; set; }
        public int DeadFishCount { get; set; }
        public int HarvestedFishCount { get; set; }
        public int CurrentFishCount { get; set; }
        public bool IsActive { get; set; }
        public List<FeedingByWeightRuleDto> FeedingRules { get; set; } = new();
    }

    public class UpdateBiometricDto
    {
        public int ProductionCycleId { get; set; }
        public DateOnly MeasurementDate { get; set; }
        public decimal? AverageWeightGrams { get; set; }
        public decimal? BiomassKg { get; set; }
        public decimal? CalculatedFeedKg { get; set; }
        public string? HealthStatus { get; set; }
        public string? Observations { get; set; }
    }
}
