using ModelContextProtocol.Protocol;
using ModelContextProtocol.Server;
using PisciDataMCP.Clients;
using System.ComponentModel;
using System.Text.Json;

namespace PisciDataMCP.Tools;

/// <summary>
/// Herramientas MCP para la consulta y registro de Cosechas.
/// </summary>
public class HarvestTools
{
    private readonly PisciDataApiClient _apiClient;

    public HarvestTools(PisciDataApiClient apiClient)
    {
        _apiClient = apiClient;
    }

    private static string? GetAuthorization(RequestContext<CallToolRequestParams> context)
    {
        var authorization = context.Params?
            .Meta?["authorization"]?
            .GetValue<string>();

        if (string.IsNullOrWhiteSpace(authorization) ||
            !authorization.StartsWith("Bearer ", StringComparison.OrdinalIgnoreCase))
        {
            return null;
        }

        return authorization;
    }

    [McpServerTool]
    [Description("Obtiene los ciclos productivos disponibles para consultar o registrar cosechas.")]
    public async Task<string> GetHarvestCycles(RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync("Harvests/cycles", authorization);
    }

    [McpServerTool]
    [Description("Obtiene el historial de cosechas registradas para un ciclo de producción.")]
    public async Task<string> GetHarvestsByCycle(
        [Description("ID numérico del ciclo de producción")] int productionCycleId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Harvests/cycle/{productionCycleId}", authorization);
    }

    [McpServerTool]
    [Description("Obtiene el resumen de cosecha (total de peces cosechados, peso total y peces restantes) de un ciclo de producción.")]
    public async Task<string> GetHarvestSummaryByCycle(
        [Description("ID numérico del ciclo de producción")] int productionCycleId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Harvests/cycle/{productionCycleId}/summary", authorization);
    }

    [McpServerTool]
    [Description("Registra una nueva cosecha (parcial o total) en un ciclo de producción.")]
    public async Task<string> CreateHarvest(
        [Description("ID numérico del ciclo de producción")] int productionCycleId,
        [Description("Fecha de cosecha (YYYY-MM-DD)")] string harvestDate,
        [Description("Cantidad de peces cosechados")] int fishCount,
        [Description("Peso total cosechado en kg (opcional)")] decimal? totalWeightKg,
        [Description("Peso promedio en gramos (opcional)")] decimal? averageWeightGrams,
        [Description("Tipo de cosecha (ej. Parcial, Total)")] string? harvestType,
        [Description("Observaciones opcionales")] string? observations,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        var payload = JsonSerializer.Serialize(new
        {
            productionCycleId,
            harvestDate,
            fishCount,
            totalWeightKg,
            averageWeightGrams,
            harvestType,
            observations
        });

        return await _apiClient.PostAsync("Harvests", payload, authorization);
    }
}
