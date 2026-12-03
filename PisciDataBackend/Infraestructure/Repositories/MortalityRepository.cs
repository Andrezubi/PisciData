using Microsoft.EntityFrameworkCore;
using PisciDataBackend.Domain.Models;
using PisciDataBackend.Infraestructure.Persistence;

namespace PisciDataBackend.Infraestructure.Repositories
{
    public class MortalityRepository : BaseRepository<Mortality>
    {
        public MortalityRepository(PiscidatadbContext context) : base(context)
        {
        }

        public async Task<List<Productioncycle>> GetAvailableCyclesAsync(int ownerUserId)
        {
            return await _context.Productioncycles
                .AsNoTracking()
                .AsSplitQuery()
                .Where(cycle => cycle.IsActive != false
                    && cycle.EndDate == null
                    && cycle.Pond.IsActive != false
                    && cycle.Pond.Farm.IsActive != false
                    && cycle.Pond.Farm.OwnerUserId == ownerUserId)
                .Include(cycle => cycle.Pond)
                    .ThenInclude(pond => pond.Farm)
                .Include(cycle => cycle.Species)
                .Include(cycle => cycle.Harvests)
                .Include(cycle => cycle.Mortalities)
                .Include(cycle => cycle.Biometrics)
                .OrderBy(cycle => cycle.Pond.Code)
                .ThenByDescending(cycle => cycle.StartDate)
                .ToListAsync();
        }

        public async Task<Productioncycle?> GetOwnedCycleAsync(int cycleId, int ownerUserId)
        {
            return await _context.Productioncycles
                .AsSplitQuery()
                .Where(cycle => cycle.Id == cycleId
                    && cycle.Pond.IsActive != false
                    && cycle.Pond.Farm.IsActive != false
                    && cycle.Pond.Farm.OwnerUserId == ownerUserId)
                .Include(cycle => cycle.Pond)
                    .ThenInclude(pond => pond.Farm)
                .Include(cycle => cycle.Species)
                .Include(cycle => cycle.Harvests)
                .Include(cycle => cycle.Mortalities)
                .Include(cycle => cycle.Biometrics)
                .FirstOrDefaultAsync();
        }

        public async Task<List<Mortality>> GetByCycleIdAsync(int cycleId)
        {
            return await _dbSet
                .AsNoTracking()
                .Where(record => record.ProductionCycleId == cycleId && record.IsActive != false)
                .OrderByDescending(record => record.MortalityDate)
                .ThenByDescending(record => record.Id)
                .ToListAsync();
        }

        public async Task<Mortality> AddWithSaveChangesAsync(Mortality mortality)
        {
            await _dbSet.AddAsync(mortality);
            await _context.SaveChangesAsync();
            return mortality;
        }
    }
}
