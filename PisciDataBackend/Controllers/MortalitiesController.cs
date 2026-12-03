using System.Security.Claims;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Application.Services;

namespace PisciDataBackend.Controllers
{
    [ApiController]
    [Authorize]
    [Route("api/[controller]")]
    public class MortalitiesController : ControllerBase
    {
        private readonly MortalityService _mortalityService;

        public MortalitiesController(MortalityService mortalityService)
        {
            _mortalityService = mortalityService;
        }

        [HttpGet("cycles")]
        [ProducesResponseType(typeof(IEnumerable<MortalityCycleDto>), StatusCodes.Status200OK)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        public async Task<ActionResult<IEnumerable<MortalityCycleDto>>> GetAvailableCycles()
        {
            if (!TryGetUserId(out var userId))
                return Unauthorized(new { message = "No se pudo identificar al usuario." });

            return Ok(await _mortalityService.GetAvailableCyclesAsync(userId));
        }

        [HttpGet("cycle/{cycleId:int}")]
        [ProducesResponseType(typeof(IEnumerable<MortalityDto>), StatusCodes.Status200OK)]
        [ProducesResponseType(StatusCodes.Status404NotFound)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        public async Task<ActionResult<IEnumerable<MortalityDto>>> GetByCycle(int cycleId)
        {
            if (!TryGetUserId(out var userId))
                return Unauthorized(new { message = "No se pudo identificar al usuario." });

            var records = await _mortalityService.GetByCycleAsync(cycleId, userId);
            return records == null
                ? NotFound(new { message = "El ciclo productivo no existe o no pertenece al usuario." })
                : Ok(records);
        }

        [HttpGet("cycle/{cycleId:int}/summary")]
        [ProducesResponseType(typeof(MortalitySummaryDto), StatusCodes.Status200OK)]
        [ProducesResponseType(StatusCodes.Status404NotFound)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        public async Task<ActionResult<MortalitySummaryDto>> GetSummary(int cycleId)
        {
            if (!TryGetUserId(out var userId))
                return Unauthorized(new { message = "No se pudo identificar al usuario." });

            var summary = await _mortalityService.GetSummaryAsync(cycleId, userId);
            return summary == null
                ? NotFound(new { message = "El ciclo productivo no existe o no pertenece al usuario." })
                : Ok(summary);
        }

        [HttpPost]
        [ProducesResponseType(typeof(MortalityDto), StatusCodes.Status201Created)]
        [ProducesResponseType(StatusCodes.Status400BadRequest)]
        [ProducesResponseType(StatusCodes.Status404NotFound)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        public async Task<ActionResult<MortalityDto>> Create([FromBody] CreateMortalityDto dto)
        {
            if (!TryGetUserId(out var userId))
                return Unauthorized(new { message = "No se pudo identificar al usuario." });

            var (created, errors) = await _mortalityService.CreateAsync(dto, userId);
            if (errors.Count > 0)
            {
                if (errors.Any(error => error.Contains("no existe", StringComparison.OrdinalIgnoreCase)
                    || error.Contains("no pertenece", StringComparison.OrdinalIgnoreCase)))
                    return NotFound(new { message = "El ciclo productivo no existe o no pertenece al usuario." });

                return BadRequest(new { message = "Los datos de mortalidad no son válidos.", errors });
            }

            return created == null
                ? NotFound(new { message = "El ciclo productivo no existe o no pertenece al usuario." })
                : CreatedAtAction(nameof(GetByCycle), new { cycleId = created.ProductionCycleId }, created);
        }

        private bool TryGetUserId(out int userId)
        {
            userId = 0;
            var userIdClaim = User.FindFirst(ClaimTypes.NameIdentifier)
                ?? User.FindFirst("UserId")
                ?? User.FindFirst("sub");

            return userIdClaim != null && int.TryParse(userIdClaim.Value, out userId);
        }
    }
}
