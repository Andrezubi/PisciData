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
    public class HarvestsController : ControllerBase
    {
        private readonly HarvestService _harvestService;

        public HarvestsController(HarvestService harvestService)
        {
            _harvestService = harvestService;
        }

        [HttpGet("cycles")]
        [ProducesResponseType(typeof(IEnumerable<HarvestCycleDto>), StatusCodes.Status200OK)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        public async Task<ActionResult<IEnumerable<HarvestCycleDto>>> GetAvailableCycles()
        {
            if (!TryGetUserId(out var userId))
                return Unauthorized(new { message = "No se pudo identificar al usuario." });

            return Ok(await _harvestService.GetAvailableCyclesAsync(userId));
        }

        [HttpGet("cycle/{cycleId:int}")]
        [ProducesResponseType(typeof(IEnumerable<HarvestDto>), StatusCodes.Status200OK)]
        [ProducesResponseType(StatusCodes.Status404NotFound)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        public async Task<ActionResult<IEnumerable<HarvestDto>>> GetByCycle(int cycleId)
        {
            if (!TryGetUserId(out var userId))
                return Unauthorized(new { message = "No se pudo identificar al usuario." });

            var harvests = await _harvestService.GetByCycleAsync(cycleId, userId);
            return harvests == null
                ? NotFound(new { message = "El ciclo productivo no existe o no pertenece al usuario." })
                : Ok(harvests);
        }

        [HttpGet("cycle/{cycleId:int}/summary")]
        [ProducesResponseType(typeof(HarvestSummaryDto), StatusCodes.Status200OK)]
        [ProducesResponseType(StatusCodes.Status404NotFound)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        public async Task<ActionResult<HarvestSummaryDto>> GetSummary(int cycleId)
        {
            if (!TryGetUserId(out var userId))
                return Unauthorized(new { message = "No se pudo identificar al usuario." });

            var summary = await _harvestService.GetSummaryAsync(cycleId, userId);
            return summary == null
                ? NotFound(new { message = "El ciclo productivo no existe o no pertenece al usuario." })
                : Ok(summary);
        }

        [HttpPost]
        [ProducesResponseType(typeof(HarvestDto), StatusCodes.Status201Created)]
        [ProducesResponseType(StatusCodes.Status400BadRequest)]
        [ProducesResponseType(StatusCodes.Status404NotFound)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        public async Task<ActionResult<HarvestDto>> Create([FromBody] CreateHarvestDto dto)
        {
            if (!TryGetUserId(out var userId))
                return Unauthorized(new { message = "No se pudo identificar al usuario." });

            var (created, errors) = await _harvestService.CreateAsync(dto, userId);
            if (errors.Count > 0)
            {
                if (errors.Any(error => error.Contains("no existe", StringComparison.OrdinalIgnoreCase)
                    || error.Contains("no pertenece", StringComparison.OrdinalIgnoreCase)))
                    return NotFound(new { message = "El ciclo productivo no existe o no pertenece al usuario." });

                return BadRequest(new { message = "Los datos de la cosecha no son válidos.", errors });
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
