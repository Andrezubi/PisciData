using Task = System.Threading.Tasks.Task;
using Microsoft.EntityFrameworkCore;
using PisciDataBackend.Domain.Models;
using PisciDataBackend.Infraestructure.Persistence;

namespace PisciDataBackend.Infraestructure.Repositories
{
    public class HarvestRepository : BaseRepository<Harvest>
    {
        public HarvestRepository(PiscidatadbContext context) : base(context)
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

        public async Task<List<Harvest>> GetByCycleIdAsync(int cycleId)
        {
            return await _dbSet
                .AsNoTracking()
                .Where(harvest => harvest.ProductionCycleId == cycleId && harvest.IsActive != false)
                .OrderByDescending(harvest => harvest.HarvestDate)
                .ThenByDescending(harvest => harvest.Id)
                .ToListAsync();
        }

        public async Task<Harvest> AddWithSaveChangesAsync(Harvest harvest)
        {
            await _dbSet.AddAsync(harvest);
            await _context.SaveChangesAsync();
            return harvest;
        }

        public async Task<Harvest?> GetByIdAsyncWithCycle(int id)
        {
            return await _dbSet
                .AsNoTracking()
                .Include(harvest => harvest.ProductionCycle)
                .FirstOrDefaultAsync(harvest => harvest.Id == id && harvest.IsActive != false);
        }
    }
}
