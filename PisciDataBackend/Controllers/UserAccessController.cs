using System.Security.Claims;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Application.Services;

namespace PisciDataBackend.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class UserAccessController : ControllerBase
    {
        private readonly UserAccessService _service;

        public UserAccessController(UserAccessService service)
        {
            _service = service;
        }

        [AllowAnonymous]
        [HttpPost("recover-password")]
        public async Task<IActionResult> RecoverPassword([FromBody] RecoverPasswordDto dto)
        {
            var error = await _service.RecoverPasswordAsync(dto);
            if (error != null) return BadRequest(new { message = error });
            return Ok(new { message = "Contraseña actualizada correctamente." });
        }

        [Authorize]
        [HttpGet("team")]
        public async Task<ActionResult<List<TeamMemberDto>>> GetTeam()
        {
            if (!TryGetUserId(out var ownerId)) return Unauthorized();
            return Ok(await _service.GetTeamAsync(ownerId));
        }

        [Authorize]
        [HttpPost("team")]
        public async Task<ActionResult<TeamMemberDto>> CreateTeamMember([FromBody] CreateTeamMemberDto dto)
        {
            if (!TryGetUserId(out var ownerId)) return Unauthorized();
            var (created, error) = await _service.CreateTeamMemberAsync(ownerId, dto);
            if (error != null) return BadRequest(new { message = error });
            return Ok(created);
        }

        [Authorize]
        [HttpPatch("{id:int}/role")]
        public async Task<ActionResult<TeamMemberDto>> UpdateRole(int id, [FromBody] UpdateUserRoleDto dto)
        {
            if (!TryGetUserId(out var ownerId)) return Unauthorized();
            var (updated, error) = await _service.UpdateRoleAsync(ownerId, id, dto.Role);
            if (error != null) return BadRequest(new { message = error });
            return Ok(updated);
        }

        [Authorize]
        [HttpPatch("{id:int}/status")]
        public async Task<ActionResult<TeamMemberDto>> UpdateStatus(int id, [FromBody] UpdateUserStatusDto dto)
        {
            if (!TryGetUserId(out var ownerId)) return Unauthorized();
            var (updated, error) = await _service.UpdateStatusAsync(ownerId, id, dto.IsActive);
            if (error != null) return BadRequest(new { message = error });
            return Ok(updated);
        }

        private bool TryGetUserId(out int userId)
        {
            userId = 0;
            var claim = User.FindFirst(ClaimTypes.NameIdentifier) ?? User.FindFirst("UserId") ?? User.FindFirst("sub");
            return claim != null && int.TryParse(claim.Value, out userId);
        }
    }
}

