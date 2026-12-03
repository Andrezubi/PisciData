using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;
using PisciDataBackend.Domain.Validators;
using PisciDataBackend.Infraestructure.Repositories;

namespace PisciDataBackend.Application.Services
{
    public class HarvestService
    {
        private readonly HarvestRepository _harvestRepository;

        public HarvestService(HarvestRepository harvestRepository)
        {
            _harvestRepository = harvestRepository;
        }

        public async Task<IEnumerable<HarvestCycleDto>> GetAvailableCyclesAsync(int userId)
        {
            var cycles = await _harvestRepository.GetAvailableCyclesAsync(userId);
            return cycles
                .Select(MapCycle)
                .Where(cycle => cycle.CurrentFishCount == null || cycle.CurrentFishCount.Value > 0);
        }

        public async Task<IEnumerable<HarvestDto>?> GetByCycleAsync(int cycleId, int userId)
        {
            var cycle = await _harvestRepository.GetOwnedCycleAsync(cycleId, userId);
            if (cycle == null)
                return null;

            var harvests = await _harvestRepository.GetByCycleIdAsync(cycleId);
            return harvests.Select(MapToDto);
        }

        public async Task<HarvestSummaryDto?> GetSummaryAsync(int cycleId, int userId)
        {
            var cycle = await _harvestRepository.GetOwnedCycleAsync(cycleId, userId);
            if (cycle == null)
                return null;

            var harvests = await _harvestRepository.GetByCycleIdAsync(cycleId);
            var ordered = harvests
                .OrderByDescending(harvest => harvest.HarvestDate)
                .ThenByDescending(harvest => harvest.Id)
                .ToList();

            return new HarvestSummaryDto
            {
                ProductionCycleId = cycleId,
                HarvestCount = ordered.Count,
                TotalHarvestedFishCount = ordered.Sum(harvest => harvest.FishCount),
                TotalHarvestedWeightKg = ordered.Sum(harvest => harvest.TotalWeightKg ?? 0m),
                LastHarvestDate = ordered.Count == 0 ? null : ordered[0].HarvestDate,
                MostRecentHarvest = ordered.Count == 0 ? null : MapToDto(ordered[0]),
                RemainingFishCount = CalculateRemainingFishCount(cycle)
            };
        }

        public async Task<(HarvestDto? Dto, List<string> Errors)> CreateAsync(CreateHarvestDto dto, int userId)
        {
            var errors = HarvestValidator.Validate(dto);
            if (errors.Count > 0)
                return (null, errors);

            var cycle = await _harvestRepository.GetOwnedCycleAsync(dto.ProductionCycleId, userId);
            if (cycle == null)
                return (null, new List<string> { "El ciclo no existe, no está activo o no pertenece al usuario." });

            if (cycle.IsActive == false || cycle.EndDate.HasValue)
                return (null, new List<string> { "El ciclo productivo no permite registrar cosechas porque está finalizado." });

            if (dto.HarvestDate < cycle.StartDate)
                return (null, new List<string> { "La fecha de cosecha no puede ser anterior al inicio del ciclo." });

            var today = DateOnly.FromDateTime(DateTime.UtcNow);
            if (dto.HarvestDate > today)
                return (null, new List<string> { "La fecha de cosecha no puede ser futura." });

            var remaining = CalculateRemainingFishCount(cycle);
            if (remaining.HasValue && dto.FishCount > remaining.Value)
                return (null, new List<string> { $"La cantidad cosechada supera los peces disponibles ({remaining.Value})." });

            var harvest = new Harvest
            {
                ProductionCycleId = dto.ProductionCycleId,
                HarvestDate = dto.HarvestDate,
                FishCount = dto.FishCount,
                TotalWeightKg = dto.TotalWeightKg,
                AverageWeightGrams = dto.AverageWeightGrams,
                HarvestType = string.IsNullOrWhiteSpace(dto.HarvestType) ? null : dto.HarvestType.Trim(),
                Observations = string.IsNullOrWhiteSpace(dto.Observations) ? null : dto.Observations.Trim(),
                IsActive = true,
                UserId = userId
            };

            var created = await _harvestRepository.AddWithSaveChangesAsync(harvest);
            return (MapToDto(created), new List<string>());
        }

        private static HarvestCycleDto MapCycle(Productioncycle cycle)
        {
            var remaining = CalculateRemainingFishCount(cycle);
            var elapsedDays = Math.Max(0, DateOnly.FromDateTime(DateTime.UtcNow).DayNumber - cycle.StartDate.DayNumber);
            var currentAge = cycle.InitialAgeDays.HasValue
                ? cycle.InitialAgeDays.Value + elapsedDays
                : (int?)null;

            var latestBiometric = cycle.Biometrics
                .Where(biometric => biometric.IsActive != false
                    && biometric.AverageWeightGrams.HasValue
                    && biometric.AverageWeightGrams.Value > 0)
                .OrderByDescending(biometric => biometric.MeasurementDate)
                .ThenByDescending(biometric => biometric.Id)
                .FirstOrDefault();

            return new HarvestCycleDto
            {
                Id = cycle.Id,
                PondId = cycle.PondId,
                SpeciesId = cycle.SpeciesId,
                FarmId = cycle.Pond.FarmId,
                FarmName = cycle.Pond.Farm.Name,
                PondCode = cycle.Pond.Code,
                PondName = cycle.Pond.Name,
                SpeciesName = cycle.Species.CommonName,
                StartDate = cycle.StartDate,
                EndDate = cycle.EndDate,
                InitialFishCount = cycle.InitialFishCount,
                CurrentFishCount = remaining,
                CurrentAverageWeightGrams = latestBiometric?.AverageWeightGrams,
                CurrentAgeDays = currentAge,
                Status = "ACTIVO"
            };
        }

        private static int? CalculateRemainingFishCount(Productioncycle cycle)
        {
            if (!cycle.InitialFishCount.HasValue)
                return null;

            var harvested = cycle.Harvests
                .Where(harvest => harvest.IsActive != false)
                .Sum(harvest => harvest.FishCount);
            var dead = cycle.Mortalities
                .Where(mortality => mortality.IsActive != false)
                .Sum(mortality => mortality.DeadFishCount);

            return Math.Max(0, cycle.InitialFishCount.Value - harvested - dead);
        }

        private static HarvestDto MapToDto(Harvest harvest)
        {
            return new HarvestDto
            {
                Id = harvest.Id,
                ProductionCycleId = harvest.ProductionCycleId,
                HarvestDate = harvest.HarvestDate,
                FishCount = harvest.FishCount,
                TotalWeightKg = harvest.TotalWeightKg,
                AverageWeightGrams = harvest.AverageWeightGrams,
                HarvestType = harvest.HarvestType,
                Observations = harvest.Observations,
                CreatedAt = harvest.CreatedAt,
                UpdatedAt = harvest.UpdatedAt,
                IsActive = harvest.IsActive
            };
        }
    }
}
