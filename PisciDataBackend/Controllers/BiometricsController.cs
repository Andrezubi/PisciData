using System.Security.Claims;
using Microsoft.AspNetCore.Mvc;
using PisciDataBackend.Application.DTOs;
using PisciDataBackend.Application.Services;

namespace PisciDataBackend.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class BiometricsController : ControllerBase
    {
        private readonly BiometricService _biometricService;

        public BiometricsController(BiometricService biometricService)
        {
            _biometricService = biometricService;
        }

        [HttpGet]
        public async Task<ActionResult<IEnumerable<BiometricDto>>> GetAll()
        {
            var biometrics = await _biometricService.GetAllAsync();
            return Ok(biometrics);
        }

        [HttpGet("cycle/{cycleId:int}")]
        public async Task<ActionResult<IEnumerable<BiometricDto>>> GetByCycle(int cycleId)
        {
            var biometrics = await _biometricService.GetByCycleAsync(cycleId);
            if (biometrics == null)
                return NotFound(new { message = "El ciclo productivo no existe." });

            return Ok(biometrics);
        }

        [HttpGet("cycle/{cycleId:int}/context")]
        public async Task<ActionResult<BiometricCycleContextDto>> GetCycleContext(int cycleId)
        {
            var context = await _biometricService.GetCycleContextAsync(cycleId);
            if (context == null)
                return NotFound(new { message = "El ciclo productivo no existe." });

            return Ok(context);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<BiometricDto>> GetById(int id)
        {
            var biometric = await _biometricService.GetByIdAsync(id);
            if (biometric == null)
                return NotFound();

            return Ok(biometric);
        }

        [HttpPost]
        public async Task<ActionResult<BiometricDto>> Create([FromBody] CreateBiometricDto dto)
        {
            TryGetUserId(out var userId);
            var (created, errors) = await _biometricService.CreateAsync(dto, userId > 0 ? userId : null);
            if (errors.Count > 0)
                return BadRequest(errors);

            return CreatedAtAction(nameof(GetById), new { id = created!.Id }, created);
        }

        [HttpPut("{id}")]
        public async Task<ActionResult<BiometricDto>> Update(int id, [FromBody] UpdateBiometricDto dto)
        {
            var (updated, errors) = await _biometricService.UpdateAsync(id, dto);
            if (errors.Count > 0)
                return BadRequest(errors);

            if (updated == null)
                return NotFound();

            return Ok(updated);
        }

        [HttpDelete("{id}")]
        public async Task<IActionResult> Delete(int id)
        {
            var deleted = await _biometricService.DeleteAsync(id);
            if (!deleted)
                return NotFound();

            return NoContent();
        }

        private bool TryGetUserId(out int userId)
        {
            var claim = User.FindFirstValue(ClaimTypes.NameIdentifier) ?? User.FindFirstValue("sub");
            return int.TryParse(claim, out userId);
        }
    }
}
