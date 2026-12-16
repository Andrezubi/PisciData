using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;
using PisciDataBackend.Infraestructure.Repositories;

namespace PisciDataBackend.Application.Services
{
    public class HealthTreatmentService
    {
        private static readonly string[] ValidSeverities = ["Baja", "Media", "Alta"];
        private static readonly string[] ValidStatuses = ["En tratamiento", "Resuelto"];

        private readonly HealthTreatmentRepository _repository;

        public HealthTreatmentService(HealthTreatmentRepository repository)
        {
            _repository = repository;
        }

        public async Task<List<HealthTreatmentResponseDto>> GetByFarmAsync(int farmId, int ownerUserId) =>
            (await _repository.GetByFarmAndOwnerAsync(farmId, ownerUserId)).Select(MapToDto).ToList();

        public async Task<List<HealthTreatmentResponseDto>> GetByCycleAsync(int cycleId, int ownerUserId) =>
            (await _repository.GetByCycleAndOwnerAsync(cycleId, ownerUserId)).Select(MapToDto).ToList();

        public async Task<(HealthTreatmentResponseDto? Created, List<string> Errors)> CreateAsync(
            CreateHealthTreatmentDto dto,
            int ownerUserId)
        {
            var errors = ValidateFields(dto.ProblemTitle, dto.Symptoms, dto.EventDate, out var parsedDate);
            if (dto.ProductionCycleId <= 0 || !await _repository.CycleBelongsToOwnerAsync(dto.ProductionCycleId, ownerUserId))
                errors.Add("El ciclo productivo seleccionado no existe o no pertenece al usuario.");

            if (errors.Count > 0) return (null, errors);

            var entity = new Healthtreatment
            {
                ProductionCycleId = dto.ProductionCycleId,
                EventDate = parsedDate,
                ProblemTitle = dto.ProblemTitle.Trim(),
                Symptoms = dto.Symptoms.Trim(),
                TreatmentName = dto.TreatmentName?.Trim(),
                Medication = dto.Medication?.Trim(),
                Dosage = dto.Dosage?.Trim(),
                Severity = NormalizeOption(dto.Severity, ValidSeverities, "Media"),
                Status = NormalizeOption(dto.Status, ValidStatuses, "En tratamiento"),
                Notes = dto.Notes?.Trim(),
                IsActive = true,
                CreatedAt = DateTime.UtcNow
            };

            await _repository.AddAsync(entity);
            var reloaded = await _repository.GetByIdForOwnerAsync(entity.Id, ownerUserId);
            return (MapToDto(reloaded ?? entity), errors);
        }

        public async Task<(HealthTreatmentResponseDto? Updated, List<string> Errors)> UpdateAsync(
            int id,
            UpdateHealthTreatmentDto dto,
            int ownerUserId)
        {
            var existing = await _repository.GetByIdForOwnerAsync(id, ownerUserId);
            if (existing == null) return (null, new List<string>());

            var errors = ValidateFields(dto.ProblemTitle, dto.Symptoms, dto.EventDate, out var parsedDate);
            if (errors.Count > 0) return (null, errors);

            existing.EventDate = parsedDate;
            existing.ProblemTitle = dto.ProblemTitle.Trim();
            existing.Symptoms = dto.Symptoms.Trim();
            existing.TreatmentName = dto.TreatmentName?.Trim();
            existing.Medication = dto.Medication?.Trim();
            existing.Dosage = dto.Dosage?.Trim();
            existing.Severity = NormalizeOption(dto.Severity, ValidSeverities, existing.Severity);
            existing.Status = NormalizeOption(dto.Status, ValidStatuses, existing.Status);
            existing.Notes = dto.Notes?.Trim();

            await _repository.UpdateAsync(existing);
            return (MapToDto(existing), errors);
        }

        public async Task<bool> DeleteAsync(int id, int ownerUserId)
        {
            var existing = await _repository.GetByIdForOwnerAsync(id, ownerUserId);
            if (existing == null) return false;

            existing.IsActive = false;
            await _repository.UpdateAsync(existing);
            return true;
        }

        private static List<string> ValidateFields(string title, string symptoms, string eventDate, out DateOnly parsedDate)
        {
            var errors = new List<string>();
            if (string.IsNullOrWhiteSpace(title))
                errors.Add("El problema sanitario es obligatorio.");
            if (string.IsNullOrWhiteSpace(symptoms))
                errors.Add("Los síntomas son obligatorios.");

            if (!DateOnly.TryParse(eventDate, out parsedDate))
                parsedDate = DateOnly.FromDateTime(DateTime.UtcNow.AddHours(-4));

            return errors;
        }

        private static string NormalizeOption(string? raw, string[] allowed, string fallback) =>
            allowed.FirstOrDefault(a => a.Equals(raw?.Trim(), StringComparison.OrdinalIgnoreCase)) ?? fallback;

        private static HealthTreatmentResponseDto MapToDto(Healthtreatment h) => new()
        {
            Id = h.Id,
            ProductionCycleId = h.ProductionCycleId,
            PondCode = h.ProductionCycle?.Pond?.Code ?? $"E-{h.ProductionCycleId}",
            PondName = h.ProductionCycle?.Pond?.Name ?? "Estanque",
            SpeciesName = h.ProductionCycle?.Species?.CommonName ?? "Especie",
            EventDate = h.EventDate.ToString("yyyy-MM-dd"),
            ProblemTitle = h.ProblemTitle,
            Symptoms = h.Symptoms,
            TreatmentName = h.TreatmentName,
            Medication = h.Medication,
            Dosage = h.Dosage,
            Severity = h.Severity,
            Status = h.Status,
            Notes = h.Notes
        };
    }
}

