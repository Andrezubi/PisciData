using Microsoft.EntityFrameworkCore;
using PisciDataBackend.Domain.Models;

namespace PisciDataBackend.Infraestructure.Repositories
{
    public class HealthTreatmentRepository
    {
        private readonly PiscidatadbContext _context;

        public HealthTreatmentRepository(PiscidatadbContext context)
        {
            _context = context;
        }

        public async Task<List<Healthtreatment>> GetByFarmAndOwnerAsync(int farmId, int ownerUserId) =>
            await _context.Healthtreatments
                .AsNoTracking()
                .Include(h => h.ProductionCycle).ThenInclude(c => c.Pond)
                .Include(h => h.ProductionCycle).ThenInclude(c => c.Species)
                .Where(h => (h.IsActive == null || h.IsActive == true)
                    && h.ProductionCycle.Pond.FarmId == farmId
                    && h.ProductionCycle.Pond.Farm.OwnerUserId == ownerUserId)
                .OrderByDescending(h => h.EventDate)
                .ThenByDescending(h => h.Id)
                .ToListAsync();

        public async Task<List<Healthtreatment>> GetByCycleAndOwnerAsync(int cycleId, int ownerUserId) =>
            await _context.Healthtreatments
                .AsNoTracking()
                .Include(h => h.ProductionCycle).ThenInclude(c => c.Pond)
                .Include(h => h.ProductionCycle).ThenInclude(c => c.Species)
                .Where(h => (h.IsActive == null || h.IsActive == true)
                    && h.ProductionCycleId == cycleId
                    && h.ProductionCycle.Pond.Farm.OwnerUserId == ownerUserId)
                .OrderByDescending(h => h.EventDate)
                .ThenByDescending(h => h.Id)
                .ToListAsync();

        public async Task<Healthtreatment?> GetByIdForOwnerAsync(int id, int ownerUserId) =>
            await _context.Healthtreatments
                .Include(h => h.ProductionCycle).ThenInclude(c => c.Pond)
                .Include(h => h.ProductionCycle).ThenInclude(c => c.Species)
                .FirstOrDefaultAsync(h => h.Id == id
                    && (h.IsActive == null || h.IsActive == true)
                    && h.ProductionCycle.Pond.Farm.OwnerUserId == ownerUserId);

        public async Task<bool> CycleBelongsToOwnerAsync(int cycleId, int ownerUserId) =>
            await _context.Productioncycles
                .AsNoTracking()
                .AnyAsync(c => c.Id == cycleId
                    && (c.IsActive == null || c.IsActive == true)
                    && c.Pond.Farm.OwnerUserId == ownerUserId);

        public async Task<Healthtreatment> AddAsync(Healthtreatment entity)
        {
            _context.Healthtreatments.Add(entity);
            await _context.SaveChangesAsync();
            return entity;
        }

        public async System.Threading.Tasks.Task UpdateAsync(Healthtreatment entity)
        {
            _context.Healthtreatments.Update(entity);
            await _context.SaveChangesAsync();
        }
    }
}
