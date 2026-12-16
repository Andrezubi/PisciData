namespace PisciDataBackend.Application.DTOs
{
    public class HealthTreatmentResponseDto
    {
        public int Id { get; set; }
        public int ProductionCycleId { get; set; }
        public string PondCode { get; set; } = string.Empty;
        public string PondName { get; set; } = string.Empty;
        public string SpeciesName { get; set; } = string.Empty;
        public string EventDate { get; set; } = string.Empty;
        public string ProblemTitle { get; set; } = string.Empty;
        public string Symptoms { get; set; } = string.Empty;
        public string? TreatmentName { get; set; }
        public string? Medication { get; set; }
        public string? Dosage { get; set; }
        public string Severity { get; set; } = "Media";
        public string Status { get; set; } = "En tratamiento";
        public string? Notes { get; set; }
    }

    public class CreateHealthTreatmentDto
    {
        public int ProductionCycleId { get; set; }
        public string EventDate { get; set; } = string.Empty;
        public string ProblemTitle { get; set; } = string.Empty;
        public string Symptoms { get; set; } = string.Empty;
        public string? TreatmentName { get; set; }
        public string? Medication { get; set; }
        public string? Dosage { get; set; }
        public string Severity { get; set; } = "Media";
        public string Status { get; set; } = "En tratamiento";
        public string? Notes { get; set; }
    }

    public class UpdateHealthTreatmentDto
    {
        public string EventDate { get; set; } = string.Empty;
        public string ProblemTitle { get; set; } = string.Empty;
        public string Symptoms { get; set; } = string.Empty;
        public string? TreatmentName { get; set; }
        public string? Medication { get; set; }
        public string? Dosage { get; set; }
        public string Severity { get; set; } = "Media";
        public string Status { get; set; } = "En tratamiento";
        public string? Notes { get; set; }
    }
}

