using Microsoft.EntityFrameworkCore;
using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Domain.Models;

namespace PisciDataBackend.Application.Services
{
    public class UserAccessService
    {
        private const int MinPasswordLength = 6;
        private static readonly string[] ValidRoles = ["Owner", "Administrador", "Técnico", "Operador"];

        private readonly PiscidatadbContext _context;

        public UserAccessService(PiscidatadbContext context)
        {
            _context = context;
        }

        public async Task<string?> RecoverPasswordAsync(RecoverPasswordDto dto)
        {
            var phone = dto.Phone?.Trim() ?? string.Empty;
            var firstName = dto.FirstName?.Trim() ?? string.Empty;
            if (string.IsNullOrWhiteSpace(phone) || string.IsNullOrWhiteSpace(firstName))
                return "Teléfono y nombre son obligatorios para verificar tu cuenta.";

            if (string.IsNullOrWhiteSpace(dto.NewPassword) || dto.NewPassword.Length < MinPasswordLength)
                return $"La nueva contraseña debe tener al menos {MinPasswordLength} caracteres.";

            var user = await _context.Users.FirstOrDefaultAsync(u => u.Phone == phone);
            if (user == null || !user.FirstName.Trim().Equals(firstName, StringComparison.OrdinalIgnoreCase))
                return "No se encontró una cuenta que coincida con ese teléfono y nombre.";

            if (user.IsActive == false)
                return "Esta cuenta está desactivada. Contacta al administrador.";

            user.PasswordHash = BCrypt.Net.BCrypt.HashPassword(dto.NewPassword);
            user.UpdatedAt = DateTime.UtcNow;
            await _context.SaveChangesAsync();
            return null;
        }

        public async Task<List<TeamMemberDto>> GetTeamAsync(int ownerUserId) =>
            await _context.Users
                .AsNoTracking()
                .Where(u => u.UserId == ownerUserId)
                .OrderByDescending(u => u.IsActive)
                .ThenBy(u => u.FirstName)
                .Select(u => MapToDto(u))
                .ToListAsync();

        public async Task<(TeamMemberDto? Created, string? Error)> CreateTeamMemberAsync(int ownerUserId, CreateTeamMemberDto dto)
        {
            var phone = dto.Phone?.Trim() ?? string.Empty;
            if (string.IsNullOrWhiteSpace(dto.FirstName) || string.IsNullOrWhiteSpace(dto.LastName) || string.IsNullOrWhiteSpace(phone))
                return (null, "Nombre, apellido y teléfono son obligatorios.");

            if (string.IsNullOrWhiteSpace(dto.Password) || dto.Password.Length < MinPasswordLength)
                return (null, $"La contraseña debe tener al menos {MinPasswordLength} caracteres.");

            if (await _context.Users.AnyAsync(u => u.Phone == phone))
                return (null, "Ese número de teléfono ya está registrado.");

            var role = ValidRoles.FirstOrDefault(r => r.Equals(dto.Role?.Trim(), StringComparison.OrdinalIgnoreCase)) ?? "Operador";
            var user = new User
            {
                FirstName = dto.FirstName.Trim(),
                LastName = dto.LastName.Trim(),
                Phone = phone,
                PasswordHash = BCrypt.Net.BCrypt.HashPassword(dto.Password),
                Role = role,
                IsActive = true,
                UserId = ownerUserId,
                CreatedAt = DateTime.UtcNow
            };

            _context.Users.Add(user);
            await _context.SaveChangesAsync();
            return (MapToDto(user), null);
        }

        public async Task<(TeamMemberDto? Updated, string? Error)> UpdateRoleAsync(int ownerUserId, int targetUserId, string role)
        {
            var member = await _context.Users.FirstOrDefaultAsync(u => u.Id == targetUserId && u.UserId == ownerUserId);
            if (member == null) return (null, "Usuario del equipo no encontrado.");

            var normalized = ValidRoles.FirstOrDefault(r => r.Equals(role?.Trim(), StringComparison.OrdinalIgnoreCase));
            if (normalized == null) return (null, "Rol no válido.");

            member.Role = normalized;
            member.UpdatedAt = DateTime.UtcNow;
            await _context.SaveChangesAsync();
            return (MapToDto(member), null);
        }

        public async Task<(TeamMemberDto? Updated, string? Error)> UpdateStatusAsync(int ownerUserId, int targetUserId, bool isActive)
        {
            var member = await _context.Users.FirstOrDefaultAsync(u => u.Id == targetUserId && u.UserId == ownerUserId);
            if (member == null) return (null, "Usuario del equipo no encontrado.");

            member.IsActive = isActive;
            member.UpdatedAt = DateTime.UtcNow;
            await _context.SaveChangesAsync();
            return (MapToDto(member), null);
        }

        private static TeamMemberDto MapToDto(User u) => new()
        {
            Id = u.Id,
            FirstName = u.FirstName,
            LastName = u.LastName,
            Phone = u.Phone,
            Role = u.Role,
            IsActive = u.IsActive ?? true
        };
    }
}

