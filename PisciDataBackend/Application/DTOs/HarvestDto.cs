namespace PisciDataBackend.Application.DTOs
{
    public class HarvestDto
    {
        public int Id { get; set; }
        public int ProductionCycleId { get; set; }
        public DateOnly HarvestDate { get; set; }
        public int FishCount { get; set; }
        public decimal? TotalWeightKg { get; set; }
        public decimal? AverageWeightGrams { get; set; }
        public string? HarvestType { get; set; }
        public string? Observations { get; set; }
        public DateTime CreatedAt { get; set; }
        public DateTime? UpdatedAt { get; set; }
        public bool? IsActive { get; set; }
    }

    public class CreateHarvestDto
    {
        public int ProductionCycleId { get; set; }
        public DateOnly HarvestDate { get; set; }
        public int FishCount { get; set; }
        public decimal? TotalWeightKg { get; set; }
        public decimal? AverageWeightGrams { get; set; }
        public string? HarvestType { get; set; }
        public string? Observations { get; set; }
    }

    public class HarvestCycleDto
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

    public class HarvestSummaryDto
    {
        public int ProductionCycleId { get; set; }
        public int HarvestCount { get; set; }
        public int TotalHarvestedFishCount { get; set; }
        public decimal TotalHarvestedWeightKg { get; set; }
        public DateOnly? LastHarvestDate { get; set; }
        public HarvestDto? MostRecentHarvest { get; set; }
        public int? RemainingFishCount { get; set; }
    }
}
