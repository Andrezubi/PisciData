namespace PisciDataBackend.Domain.Models
{
    public class Healthtreatment
    {
        public int Id { get; set; }
        public int ProductionCycleId { get; set; }
        public DateOnly EventDate { get; set; }
        public string ProblemTitle { get; set; } = string.Empty;
        public string Symptoms { get; set; } = string.Empty;
        public string? TreatmentName { get; set; }
        public string? Medication { get; set; }
        public string? Dosage { get; set; }
        public string Severity { get; set; } = "Media";
        public string Status { get; set; } = "En tratamiento";
        public string? Notes { get; set; }
        public bool? IsActive { get; set; } = true;
        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;

        public virtual Productioncycle ProductionCycle { get; set; } = null!;
    }
}

