using PisciDataBackend.Application.DTOs;

namespace PisciDataBackend.Domain.Validators
{
    public static class MortalityValidator
    {
        public static List<string> Validate(CreateMortalityDto dto)
        {
            var errors = new List<string>();

            if (dto.ProductionCycleId <= 0)
                errors.Add("El identificador del ciclo productivo es obligatorio.");

            if (dto.MortalityDate == default)
                errors.Add("La fecha del evento de mortalidad es obligatoria.");

            if (dto.DeadFishCount <= 0)
                errors.Add("La cantidad de peces muertos debe ser mayor que cero.");

            if (dto.Cause?.Length > 255)
                errors.Add("La causa no puede superar los 255 caracteres.");

            if (dto.ObservedSigns?.Length > 1000)
                errors.Add("Los signos observados no pueden superar los 1000 caracteres.");

            if (dto.Observations?.Length > 1000)
                errors.Add("Las observaciones no pueden superar los 1000 caracteres.");

            return errors;
        }
    }
}
