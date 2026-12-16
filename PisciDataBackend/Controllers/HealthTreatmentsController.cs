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
    public class HealthTreatmentsController : ControllerBase
    {
        private readonly HealthTreatmentService _service;

        public HealthTreatmentsController(HealthTreatmentService service)
        {
            _service = service;
        }

        [HttpGet("farm/{farmId:int}")]
        public async Task<ActionResult<List<HealthTreatmentResponseDto>>> GetByFarm(int farmId)
        {
            if (!TryGetUserId(out var userId)) return Unauthorized();
            return Ok(await _service.GetByFarmAsync(farmId, userId));
        }

        [HttpGet("cycle/{cycleId:int}")]
        public async Task<ActionResult<List<HealthTreatmentResponseDto>>> GetByCycle(int cycleId)
        {
            if (!TryGetUserId(out var userId)) return Unauthorized();
            return Ok(await _service.GetByCycleAsync(cycleId, userId));
        }

        [HttpPost]
        public async Task<ActionResult<HealthTreatmentResponseDto>> Create([FromBody] CreateHealthTreatmentDto dto)
        {
            if (!TryGetUserId(out var userId)) return Unauthorized();
            var (created, errors) = await _service.CreateAsync(dto, userId);
            if (errors.Count > 0) return BadRequest(new { errors });
            return Ok(created);
        }

        [HttpPut("{id:int}")]
        public async Task<ActionResult<HealthTreatmentResponseDto>> Update(int id, [FromBody] UpdateHealthTreatmentDto dto)
        {
            if (!TryGetUserId(out var userId)) return Unauthorized();
            var (updated, errors) = await _service.UpdateAsync(id, dto, userId);
            if (errors.Count > 0) return BadRequest(new { errors });
            if (updated == null) return NotFound();
            return Ok(updated);
        }

        [HttpDelete("{id:int}")]
        public async Task<IActionResult> Delete(int id)
        {
            if (!TryGetUserId(out var userId)) return Unauthorized();
            return await _service.DeleteAsync(id, userId) ? NoContent() : NotFound();
        }

        private bool TryGetUserId(out int userId)
        {
            userId = 0;
            var claim = User.FindFirst(ClaimTypes.NameIdentifier)
                ?? User.FindFirst("UserId")
                ?? User.FindFirst("sub");
            return claim != null && int.TryParse(claim.Value, out userId);
        }
    }
}

