using Microsoft.EntityFrameworkCore;
using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;

namespace PisciDataBackend.Application.Services
{
    public class SpeciesService
    {
        private readonly PiscidatadbContext _context;

        public SpeciesService(PiscidatadbContext context)
        {
            _context = context;
        }

        public async Task<List<SpeciesDetailDto>> GetAllAsync() =>
            await _context.Species
                .AsNoTracking()
                .Where(s => s.IsActive == null || s.IsActive == true)
                .OrderBy(s => s.CommonName)
                .Select(s => new SpeciesDetailDto
                {
                    Id = s.Id,
                    CommonName = s.CommonName,
                    ScientificName = s.ScientificName,
                    Description = s.Description
                })
                .ToListAsync();

        public async Task<(SpeciesDetailDto? Created, string? Error)> CreateAsync(CreateSpeciesDto dto, int userId)
        {
            var commonName = dto.CommonName?.Trim() ?? string.Empty;
            if (string.IsNullOrWhiteSpace(commonName))
                return (null, "El nombre común de la especie es obligatorio.");

            var exists = await _context.Species.AnyAsync(s =>
                (s.IsActive == null || s.IsActive == true) &&
                s.CommonName.ToLower() == commonName.ToLower());

            if (exists)
                return (null, $"La especie '{commonName}' ya está registrada.");

            var entity = new Species
            {
                CommonName = commonName,
                ScientificName = dto.ScientificName?.Trim(),
                Description = dto.Description?.Trim(),
                IsActive = true,
                UserId = userId,
                CreatedAt = DateTime.UtcNow
            };

            _context.Species.Add(entity);
            await _context.SaveChangesAsync();

            return (new SpeciesDetailDto
            {
                Id = entity.Id,
                CommonName = entity.CommonName,
                ScientificName = entity.ScientificName,
                Description = entity.Description
            }, null);
        }
    }
}

