using Microsoft.EntityFrameworkCore;
using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;

namespace PisciDataBackend.Application.Services
{
    public class ReportService
    {
        private readonly PiscidatadbContext _context;

        public ReportService(PiscidatadbContext context)
        {
            _context = context;
        }

        public async Task<FarmReportDto?> GetFarmReportAsync(int farmId, int userId)
        {
            var farm = await _context.Farms
                .AsNoTracking()
                .FirstOrDefaultAsync(f => f.Id == farmId && f.OwnerUserId == userId && f.IsActive == true);

            if (farm == null) return null;

            var ponds = await _context.Ponds
                .AsNoTracking()
                .Where(p => p.FarmId == farmId && (p.IsActive == null || p.IsActive == true))
                .ToListAsync();

            var pondIds = ponds.Select(p => p.Id).ToList();

            var cycles = await _context.Productioncycles
                .AsNoTracking()
                .Include(c => c.Pond)
                .Include(c => c.Species)
                .Where(c => pondIds.Contains(c.PondId) && (c.IsActive == null || c.IsActive == true))
                .ToListAsync();

            var activeCycleIds = cycles.Where(c => c.EndDate == null).Select(c => c.Id).ToList();

            var biometrics = await _context.Biometrics
                .AsNoTracking()
                .Where(b => activeCycleIds.Contains(b.ProductionCycleId) && (b.IsActive == null || b.IsActive == true))
                .OrderByDescending(b => b.MeasurementDate)
                .ThenByDescending(b => b.Id)
                .ToListAsync();

            var mortalities = await _context.Mortalities
                .AsNoTracking()
                .Where(m => activeCycleIds.Contains(m.ProductionCycleId) && (m.IsActive == null || m.IsActive == true))
                .ToListAsync();

            var harvests = await _context.Harvests
                .AsNoTracking()
                .Where(h => activeCycleIds.Contains(h.ProductionCycleId) && (h.IsActive == null || h.IsActive == true))
                .ToListAsync();

            var feedings = await _context.Feedings
                .AsNoTracking()
                .Where(f => activeCycleIds.Contains(f.ProductionCycleId) && (f.IsActive == null || f.IsActive == true))
                .ToListAsync();

            var feeds = await _context.Feeds
                .AsNoTracking()
                .Where(f => f.FarmId == farmId && (f.IsActive == null || f.IsActive == true))
                .ToListAsync();

            var supplies = await _context.Supplies
                .AsNoTracking()
                .Where(s => s.FarmId == farmId && (s.IsActive == null || s.IsActive == true))
                .ToListAsync();

            var tasks = await _context.Tasks
                .AsNoTracking()
                .Where(t => t.FarmId == farmId && (t.IsActive == null || t.IsActive == true))
                .ToListAsync();

            var waterHistoryDesc = await _context.Waterqualities
                .AsNoTracking()
                .Where(w => activeCycleIds.Contains(w.ProductionCycleId) && (w.IsActive == null || w.IsActive == true))
                .OrderByDescending(w => w.MeasurementDate)
                .ThenByDescending(w => w.MeasurementTime)
                .Take(AquacultureThresholds.MaxHistoryPoints)
                .ToListAsync();

            return FarmReportCalculator.BuildReport(
                farm, ponds, cycles, biometrics, mortalities, harvests,
                feedings, feeds, supplies, tasks, waterHistoryDesc);
        }
    }
}
