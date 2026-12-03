using Task = System.Threading.Tasks.Task;
using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;
using PisciDataBackend.Domain.Validators;
using PisciDataBackend.Infraestructure.Persistence;
using PisciDataBackend.Infraestructure.Repositories;

namespace PisciDataBackend.Application.Services
{
    public class BiometricService
    {
        private readonly BiometricRepository _biometricRepository;

        public BiometricService(BiometricRepository biometricRepository)
        {
            _biometricRepository = biometricRepository;
        }

        public async Task<IEnumerable<BiometricDto>> GetAllAsync()
        {
            var biometrics = await _biometricRepository.GetAllAsync();
            return biometrics.Select(MapToDto);
        }

        public async Task<BiometricDto?> GetByIdAsync(int id)
        {
            var biometric = await _biometricRepository.GetByIdAsync(id);
            return biometric == null ? null : MapToDto(biometric);
        }

        public async Task<IEnumerable<BiometricDto>?> GetByCycleAsync(int cycleId)
        {
            var cycle = await _biometricRepository.GetCycleWithCountsAsync(cycleId);
            if (cycle == null)
                return null;

            var biometrics = await _biometricRepository.GetByProductionCycleIdAsync(cycleId);
            return biometrics.Select(MapToDto);
        }

        public async Task<BiometricCycleContextDto?> GetCycleContextAsync(int cycleId)
        {
            var cycle = await _biometricRepository.GetCycleWithCountsAsync(cycleId);
            if (cycle == null)
                return null;

            var deadFish = cycle.Mortalities
                .Where(m => m.IsActive != false)
                .Sum(m => m.DeadFishCount);
            var harvestedFish = cycle.Harvests
                .Where(h => h.IsActive != false)
                .Sum(h => h.FishCount);
            var initialFish = cycle.InitialFishCount ?? 0;
            var currentFish = Math.Max(0, initialFish - deadFish - harvestedFish);

            var weightRecords = await _biometricRepository.GetFeedingByWeightListAsync(cycle.SpeciesId);
            var candidates = weightRecords.Where(r => r.SpeciesId == cycle.SpeciesId).ToList();
            if (candidates.Count == 0)
                candidates = weightRecords.Where(r => r.SpeciesId == null).ToList();

            return new BiometricCycleContextDto
            {
                ProductionCycleId = cycle.Id,
                PondName = cycle.Pond?.Name ?? cycle.Pond?.Code ?? $"Estanque #{cycle.PondId}",
                SpeciesId = cycle.SpeciesId,
                SpeciesName = cycle.Species?.CommonName ?? "Especie",
                InitialFishCount = initialFish,
                DeadFishCount = deadFish,
                HarvestedFishCount = harvestedFish,
                CurrentFishCount = currentFish,
                IsActive = cycle.IsActive != false && cycle.EndDate == null,
                FeedingRules = candidates.Select(r => new FeedingByWeightRuleDto
                {
                    SpeciesId = r.SpeciesId,
                    MinimumWeightGrams = r.MinimumWeightGrams,
                    MaximumWeightGrams = r.MaximumWeightGrams,
                    FeedingRatePercentage = r.FeedingRatePercentage,
                    FeedPhase = r.FeedPhase,
                    DailyMeals = r.DailyMeals
                }).ToList()
            };
        }

        public async Task<(BiometricDto? Dto, List<string> Errors)> CreateAsync(CreateBiometricDto dto, int? userId = null)
        {
            var errors = BiometricValidator.Validate(dto);
            if (errors.Count > 0)
                return (null, errors);

            var cycle = await _biometricRepository.GetCycleWithCountsAsync(dto.ProductionCycleId);
            if (cycle == null)
            {
                errors.Add("El ciclo productivo no existe.");
                return (null, errors);
            }

            if (cycle.IsActive == false || cycle.EndDate != null)
            {
                errors.Add("Solo se pueden registrar biometrías en ciclos productivos activos.");
                return (null, errors);
            }

            decimal? averageWeightGrams = dto.AverageWeightGrams;
            decimal? biomassKg = dto.BiomassKg;
            decimal? calculatedFeedKg = dto.CalculatedFeedKg;
            var sampleEntities = new List<Biometricssample>();

            if (dto.Samples != null && dto.Samples.Count > 0)
            {
                decimal totalFishWeightSumKg = 0m;
                int totalFishCountSum = 0;

                for (int i = 0; i < dto.Samples.Count; i++)
                {
                    var sample = dto.Samples[i];
                    if (sample.BucketWaterWeightKg < 0)
                        errors.Add($"Muestra #{i + 1}: el peso del balde con agua no puede ser negativo.");
                    if (sample.BucketWithFishWeightKg <= sample.BucketWaterWeightKg)
                        errors.Add($"Muestra #{i + 1}: el peso del balde con peces debe ser mayor al peso del balde solo con agua.");
                    if (sample.FishCount <= 0)
                        errors.Add($"Muestra #{i + 1}: la cantidad de peces debe ser mayor a 0.");

                    if (errors.Count > 0)
                        continue;

                    var netFishWeightKg = Math.Round(sample.BucketWithFishWeightKg - sample.BucketWaterWeightKg, 3);
                    var sampleAvgGrams = Math.Round((netFishWeightKg * 1000m) / sample.FishCount, 2);

                    totalFishWeightSumKg += netFishWeightKg;
                    totalFishCountSum += sample.FishCount;

                    sampleEntities.Add(new Biometricssample
                    {
                        SampleNumber = i + 1,
                        BucketWaterWeightKg = Math.Round(sample.BucketWaterWeightKg, 3),
                        BucketWithFishWeightKg = Math.Round(sample.BucketWithFishWeightKg, 3),
                        FishCount = sample.FishCount,
                        TotalFishWeightKg = netFishWeightKg,
                        AverageWeightGrams = sampleAvgGrams,
                        CreatedAt = DateTime.UtcNow,
                        IsActive = true,
                        UserId = userId
                    });
                }

                if (errors.Count > 0)
                    return (null, errors);

                averageWeightGrams = Math.Round((totalFishWeightSumKg * 1000m) / totalFishCountSum, 2);

                var deadFish = cycle.Mortalities
                    .Where(m => m.IsActive != false)
                    .Sum(m => m.DeadFishCount);
                var harvestedFish = cycle.Harvests
                    .Where(h => h.IsActive != false)
                    .Sum(h => h.FishCount);
                var currentFishCount = Math.Max(0, (cycle.InitialFishCount ?? 0) - deadFish - harvestedFish);

                biomassKg = Math.Round((currentFishCount * averageWeightGrams.Value) / 1000m, 3);

                var weightRecords = await _biometricRepository.GetFeedingByWeightListAsync(cycle.SpeciesId);
                var weightCandidates = weightRecords.Where(r => r.SpeciesId == cycle.SpeciesId).ToList();
                if (weightCandidates.Count == 0)
                    weightCandidates = weightRecords.Where(r => r.SpeciesId == null).ToList();

                Feedingbyweight? matchedWeight = weightCandidates
                    .Where(r => r.MinimumWeightGrams <= averageWeightGrams.Value && r.MaximumWeightGrams >= averageWeightGrams.Value)
                    .OrderBy(r => r.MaximumWeightGrams - r.MinimumWeightGrams)
                    .FirstOrDefault();

                if (matchedWeight == null && weightCandidates.Count > 0)
                {
                    var maxWeight = weightCandidates.Max(r => r.MaximumWeightGrams);
                    matchedWeight = averageWeightGrams.Value >= maxWeight
                        ? weightCandidates.OrderByDescending(r => r.MaximumWeightGrams).FirstOrDefault()
                        : weightCandidates.OrderBy(r => r.MinimumWeightGrams).FirstOrDefault();
                }

                var feedingRate = matchedWeight?.FeedingRatePercentage ?? 0m;
                calculatedFeedKg = Math.Round(biomassKg.Value * (feedingRate / 100m), 3);
            }

            var biometric = new Biometric
            {
                ProductionCycleId = dto.ProductionCycleId,
                MeasurementDate = dto.MeasurementDate,
                AverageWeightGrams = averageWeightGrams,
                BiomassKg = biomassKg,
                CalculatedFeedKg = calculatedFeedKg,
                HealthStatus = string.IsNullOrWhiteSpace(dto.HealthStatus) ? null : dto.HealthStatus.Trim(),
                Observations = string.IsNullOrWhiteSpace(dto.Observations) ? null : dto.Observations.Trim(),
                CreatedAt = DateTime.UtcNow,
                IsActive = true,
                UserId = userId,
                Biometricssamples = sampleEntities
            };

            await _biometricRepository.AddAsync(biometric);
            return (MapToDto(biometric), errors);
        }

        public async Task<(BiometricDto? Dto, List<string> Errors)> UpdateAsync(int id, UpdateBiometricDto dto)
        {
            var errors = BiometricValidator.Validate(dto);
            if (errors.Count > 0)
                return (null, errors);

            var biometric = await _biometricRepository.GetByIdAsync(id);
            if (biometric == null)
                return (null, errors);

            biometric.ProductionCycleId = dto.ProductionCycleId;
            biometric.MeasurementDate = dto.MeasurementDate;
            biometric.AverageWeightGrams = dto.AverageWeightGrams;
            biometric.BiomassKg = dto.BiomassKg;
            biometric.CalculatedFeedKg = dto.CalculatedFeedKg;
            biometric.HealthStatus = dto.HealthStatus;
            biometric.Observations = dto.Observations;
            biometric.UpdatedAt = DateTime.UtcNow;

            await _biometricRepository.UpdateAsync(biometric);
            return (MapToDto(biometric), errors);
        }

        public async Task<bool> DeleteAsync(int id)
        {
            var biometric = await _biometricRepository.GetByIdAsync(id);
            if (biometric == null)
                return false;

            await _biometricRepository.DeleteAsync(biometric);
            return true;
        }

        private static BiometricDto MapToDto(Biometric biometric)
        {
            return new BiometricDto
            {
                Id = biometric.Id,
                ProductionCycleId = biometric.ProductionCycleId,
                MeasurementDate = biometric.MeasurementDate,
                AverageWeightGrams = biometric.AverageWeightGrams,
                BiomassKg = biometric.BiomassKg,
                CalculatedFeedKg = biometric.CalculatedFeedKg,
                HealthStatus = biometric.HealthStatus,
                Observations = biometric.Observations,
                CreatedAt = biometric.CreatedAt,
                UpdatedAt = biometric.UpdatedAt,
                IsActive = biometric.IsActive,
                Samples = biometric.Biometricssamples
                    .Where(s => s.IsActive != false)
                    .OrderBy(s => s.SampleNumber)
                    .ThenBy(s => s.Id)
                    .Select(s => new BiometricssampleDto
                    {
                        Id = s.Id,
                        BiometricsId = s.BiometricsId,
                        SampleNumber = s.SampleNumber,
                        BucketWaterWeightKg = s.BucketWaterWeightKg,
                        BucketWithFishWeightKg = s.BucketWithFishWeightKg,
                        FishCount = s.FishCount,
                        TotalFishWeightKg = s.TotalFishWeightKg,
                        AverageWeightGrams = s.AverageWeightGrams,
                        CreatedAt = s.CreatedAt,
                        UpdatedAt = s.UpdatedAt,
                        IsActive = s.IsActive
                    })
                    .ToList()
            };
        }
    }
}
