using PisciDataBackend.Application.DTOs;

namespace PisciDataBackend.Domain.Validators
{
    public static class HarvestValidator
    {
        public static List<string> Validate(CreateHarvestDto dto)
        {
            var errors = new List<string>();

            if (dto.ProductionCycleId <= 0)
                errors.Add("El identificador del ciclo productivo es obligatorio.");

            if (dto.HarvestDate == default)
                errors.Add("La fecha de cosecha es obligatoria.");

            if (dto.FishCount <= 0)
                errors.Add("La cantidad de peces cosechados debe ser mayor que cero.");

            if (dto.TotalWeightKg.HasValue && dto.TotalWeightKg.Value < 0)
                errors.Add("El peso total cosechado no puede ser negativo.");

            if (dto.AverageWeightGrams.HasValue && dto.AverageWeightGrams.Value < 0)
                errors.Add("El peso promedio no puede ser negativo.");

            if (dto.HarvestType?.Length > 100)
                errors.Add("El tipo de cosecha no puede superar los 100 caracteres.");

            if (dto.Observations?.Length > 1000)
                errors.Add("Las observaciones no pueden superar los 1000 caracteres.");

            return errors;
        }
    }
}
