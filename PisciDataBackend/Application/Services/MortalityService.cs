using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;
using PisciDataBackend.Domain.Validators;
using PisciDataBackend.Infraestructure.Repositories;

namespace PisciDataBackend.Application.Services
{
    public class MortalityService
    {
        private readonly MortalityRepository _mortalityRepository;

        public MortalityService(MortalityRepository mortalityRepository)
        {
            _mortalityRepository = mortalityRepository;
        }

        public async Task<IEnumerable<MortalityCycleDto>> GetAvailableCyclesAsync(int userId)
        {
            var cycles = await _mortalityRepository.GetAvailableCyclesAsync(userId);
            return cycles
                .Select(MapCycle)
                .Where(cycle => cycle.CurrentFishCount == null || cycle.CurrentFishCount.Value > 0);
        }

        public async Task<IEnumerable<MortalityDto>?> GetByCycleAsync(int cycleId, int userId)
        {
            var cycle = await _mortalityRepository.GetOwnedCycleAsync(cycleId, userId);
            if (cycle == null)
                return null;

            var records = await _mortalityRepository.GetByCycleIdAsync(cycleId);
            return records.Select(MapToDto);
        }

        public async Task<MortalitySummaryDto?> GetSummaryAsync(int cycleId, int userId)
        {
            var cycle = await _mortalityRepository.GetOwnedCycleAsync(cycleId, userId);
            if (cycle == null)
                return null;

            var records = await _mortalityRepository.GetByCycleIdAsync(cycleId);
            var ordered = records
                .OrderByDescending(record => record.MortalityDate)
                .ThenByDescending(record => record.Id)
                .ToList();

            var totalDead = ordered.Sum(record => record.DeadFishCount);
            decimal mortalityPercentage = cycle.InitialFishCount.HasValue && cycle.InitialFishCount.Value > 0
                ? Math.Round(totalDead * 100m / cycle.InitialFishCount.Value, 2)
                : 0m;

            return new MortalitySummaryDto
            {
                ProductionCycleId = cycleId,
                MortalityEventCount = ordered.Count,
                TotalDeadFishCount = totalDead,
                MortalityPercentage = mortalityPercentage,
                LastMortalityDate = ordered.Count == 0 ? null : ordered[0].MortalityDate,
                MostRecentEvent = ordered.Count == 0 ? null : MapToDto(ordered[0]),
                RemainingFishCount = CalculateRemainingFishCount(cycle)
            };
        }

        public async Task<(MortalityDto? Dto, List<string> Errors)> CreateAsync(CreateMortalityDto dto, int userId)
        {
            var errors = MortalityValidator.Validate(dto);
            if (errors.Count > 0)
                return (null, errors);

            var cycle = await _mortalityRepository.GetOwnedCycleAsync(dto.ProductionCycleId, userId);
            if (cycle == null)
                return (null, new List<string> { "El ciclo no existe, no está activo o no pertenece al usuario." });

            if (cycle.IsActive == false || cycle.EndDate.HasValue)
                return (null, new List<string> { "El ciclo productivo no permite registrar mortalidad porque está finalizado." });

            if (dto.MortalityDate < cycle.StartDate)
                return (null, new List<string> { "La fecha del evento no puede ser anterior al inicio del ciclo." });

            var today = DateOnly.FromDateTime(DateTime.UtcNow);
            if (dto.MortalityDate > today)
                return (null, new List<string> { "La fecha del evento no puede ser futura." });

            var remaining = CalculateRemainingFishCount(cycle);
            if (remaining.HasValue && dto.DeadFishCount > remaining.Value)
                return (null, new List<string> { $"La cantidad de peces muertos supera los peces disponibles ({remaining.Value})." });

            var record = new Mortality
            {
                ProductionCycleId = dto.ProductionCycleId,
                MortalityDate = dto.MortalityDate,
                DeadFishCount = dto.DeadFishCount,
                Cause = string.IsNullOrWhiteSpace(dto.Cause) ? null : dto.Cause.Trim(),
                ObservedSigns = string.IsNullOrWhiteSpace(dto.ObservedSigns) ? null : dto.ObservedSigns.Trim(),
                Observations = string.IsNullOrWhiteSpace(dto.Observations) ? null : dto.Observations.Trim(),
                IsActive = true,
                UserId = userId
            };

            var created = await _mortalityRepository.AddWithSaveChangesAsync(record);
            return (MapToDto(created), new List<string>());
        }

        private static MortalityCycleDto MapCycle(Productioncycle cycle)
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

            return new MortalityCycleDto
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

        private static MortalityDto MapToDto(Mortality record)
        {
            return new MortalityDto
            {
                Id = record.Id,
                ProductionCycleId = record.ProductionCycleId,
                MortalityDate = record.MortalityDate,
                DeadFishCount = record.DeadFishCount,
                Cause = record.Cause,
                ObservedSigns = record.ObservedSigns,
                Observations = record.Observations,
                CreatedAt = record.CreatedAt,
                UpdatedAt = record.UpdatedAt,
                IsActive = record.IsActive
            };
        }
    }
}
