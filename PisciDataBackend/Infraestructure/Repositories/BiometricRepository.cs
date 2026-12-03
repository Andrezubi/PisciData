using Task = System.Threading.Tasks.Task;
using Microsoft.EntityFrameworkCore;
using PisciDataBackend.Domain.Models;
using PisciDataBackend.Infraestructure.Persistence;

namespace PisciDataBackend.Infraestructure.Repositories
{
    public class BiometricRepository : BaseRepository<Biometric>
    {
        public BiometricRepository(PiscidatadbContext context) : base(context)
        {
        }

        public override async Task<IEnumerable<Biometric>> GetAllAsync()
        {
            return await _dbSet
                .Include(x => x.Biometricssamples.Where(s => s.IsActive != false))
                .Where(x => x.IsActive != false)
                .OrderByDescending(x => x.MeasurementDate)
                .ThenByDescending(x => x.Id)
                .ToListAsync();
        }

        public override async Task<Biometric?> GetByIdAsync(int id)
        {
            return await _dbSet
                .Include(x => x.Biometricssamples.Where(s => s.IsActive != false))
                .FirstOrDefaultAsync(x => x.Id == id && x.IsActive != false);
        }

        public async Task<List<Biometric>> GetByProductionCycleIdAsync(int cycleId)
        {
            return await _dbSet
                .Include(x => x.Biometricssamples.Where(s => s.IsActive != false))
                .Where(x => x.ProductionCycleId == cycleId && x.IsActive != false)
                .OrderByDescending(x => x.MeasurementDate)
                .ThenByDescending(x => x.Id)
                .ToListAsync();
        }

        public async Task<Productioncycle?> GetCycleWithCountsAsync(int cycleId)
        {
            return await _context.Productioncycles
                .Include(pc => pc.Pond)
                .Include(pc => pc.Species)
                .Include(pc => pc.Mortalities)
                .Include(pc => pc.Harvests)
                .FirstOrDefaultAsync(pc => pc.Id == cycleId);
        }

        public async Task<List<Feedingbyweight>> GetFeedingByWeightListAsync(int speciesId)
        {
            return await _context.Feedingbyweights
                .Where(f => f.IsActive != false && (f.SpeciesId == speciesId || f.SpeciesId == null))
                .OrderBy(f => f.MinimumWeightGrams)
                .ToListAsync();
        }

        public override async Task DeleteAsync(Biometric entity)
        {
            entity.IsActive = false;
            entity.UpdatedAt = DateTime.UtcNow;
            _dbSet.Update(entity);
            await _context.SaveChangesAsync();
        }
    }
}
