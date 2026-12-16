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
    public class SpeciesController : ControllerBase
    {
        private readonly SpeciesService _service;

        public SpeciesController(SpeciesService service)
        {
            _service = service;
        }

        [HttpGet]
        public async Task<ActionResult<List<SpeciesDetailDto>>> GetAll() =>
            Ok(await _service.GetAllAsync());

        [HttpPost]
        public async Task<ActionResult<SpeciesDetailDto>> Create([FromBody] CreateSpeciesDto dto)
        {
            var claim = User.FindFirst(ClaimTypes.NameIdentifier) ?? User.FindFirst("UserId") ?? User.FindFirst("sub");
            if (claim == null || !int.TryParse(claim.Value, out var userId))
                return Unauthorized();

            var (created, error) = await _service.CreateAsync(dto, userId);
            if (error != null) return BadRequest(new { message = error });
            return Ok(created);
        }
    }
}

