namespace PisciDataBackend.Application.DTOs
{
    public class MortalityDto
    {
        public int Id { get; set; }
        public int ProductionCycleId { get; set; }
        public DateOnly MortalityDate { get; set; }
        public int DeadFishCount { get; set; }
        public string? Cause { get; set; }
        public string? ObservedSigns { get; set; }
        public string? Observations { get; set; }
        public DateTime CreatedAt { get; set; }
        public DateTime? UpdatedAt { get; set; }
        public bool? IsActive { get; set; }
    }

    public class CreateMortalityDto
    {
        public int ProductionCycleId { get; set; }
        public DateOnly MortalityDate { get; set; }
        public int DeadFishCount { get; set; }
        public string? Cause { get; set; }
        public string? ObservedSigns { get; set; }
        public string? Observations { get; set; }
    }

    public class MortalityCycleDto
    {
        public int Id { get; set; }
        public int PondId { get; set; }
        public int SpeciesId { get; set; }
        public int FarmId { get; set; }
        public string FarmName { get; set; } = null!;
        public string PondCode { get; set; } = null!;
        public string? PondName { get; set; }
        public string SpeciesName { get; set; } = null!;
        public DateOnly StartDate { get; set; }
        public DateOnly? EndDate { get; set; }
        public int? InitialFishCount { get; set; }
        public int? CurrentFishCount { get; set; }
        public decimal? CurrentAverageWeightGrams { get; set; }
        public int? CurrentAgeDays { get; set; }
        public string Status { get; set; } = null!;
    }

    public class MortalitySummaryDto
    {
        public int ProductionCycleId { get; set; }
        public int MortalityEventCount { get; set; }
        public int TotalDeadFishCount { get; set; }
        public decimal MortalityPercentage { get; set; }
        public DateOnly? LastMortalityDate { get; set; }
        public MortalityDto? MostRecentEvent { get; set; }
        public int? RemainingFishCount { get; set; }
    }
}
