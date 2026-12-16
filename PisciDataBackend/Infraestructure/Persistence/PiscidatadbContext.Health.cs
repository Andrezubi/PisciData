using Microsoft.EntityFrameworkCore;

namespace PisciDataBackend.Domain.Models;

public partial class PiscidatadbContext
{
    public virtual DbSet<Healthtreatment> Healthtreatments { get; set; }

    partial void OnModelCreatingPartial(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<Healthtreatment>(entity =>
        {
            entity.HasKey(e => e.Id).HasName("PRIMARY");
            entity.ToTable("healthtreatments");

            entity.Property(e => e.ProblemTitle).HasMaxLength(200).IsRequired();
            entity.Property(e => e.Symptoms).HasMaxLength(600).IsRequired();
            entity.Property(e => e.TreatmentName).HasMaxLength(200);
            entity.Property(e => e.Medication).HasMaxLength(150);
            entity.Property(e => e.Dosage).HasMaxLength(120);
            entity.Property(e => e.Severity).HasMaxLength(30).HasDefaultValue("Media");
            entity.Property(e => e.Status).HasMaxLength(40).HasDefaultValue("En tratamiento");
            entity.Property(e => e.Notes).HasMaxLength(600);
            entity.Property(e => e.IsActive).HasDefaultValue(true);
            entity.Property(e => e.CreatedAt).HasColumnType("datetime");

            entity.HasOne(d => d.ProductionCycle)
                .WithMany()
                .HasForeignKey(d => d.ProductionCycleId)
                .OnDelete(DeleteBehavior.ClientSetNull)
                .HasConstraintName("FK_HealthTreatment_ProductionCycle");
        });
    }
}

