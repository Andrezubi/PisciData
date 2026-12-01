using ModelContextProtocol.Protocol;
using ModelContextProtocol.Server;
using PisciDataMCP.Clients;
using System.ComponentModel;
using System.Text.Json;

namespace PisciDataMCP.Tools;

/// <summary>
/// Herramientas MCP para la consulta y registro de Mortalidad (bajas) en ciclos productivos.
/// </summary>
public class MortalityTools
{
    private readonly PisciDataApiClient _apiClient;

    public MortalityTools(PisciDataApiClient apiClient)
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
    [Description("Obtiene los ciclos productivos disponibles para consultar o registrar mortalidad.")]
    public async Task<string> GetMortalityCycles(RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync("Mortalities/cycles", authorization);
    }

    [McpServerTool]
    [Description("Obtiene el historial de eventos de mortalidad de un ciclo de producción.")]
    public async Task<string> GetMortalitiesByCycle(
        [Description("ID numérico del ciclo de producción")] int productionCycleId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Mortalities/cycle/{productionCycleId}", authorization);
    }

    [McpServerTool]
    [Description("Obtiene el resumen de mortalidad (total de bajas, porcentaje de mortalidad y peces restantes) de un ciclo de producción.")]
    public async Task<string> GetMortalitySummaryByCycle(
        [Description("ID numérico del ciclo de producción")] int productionCycleId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Mortalities/cycle/{productionCycleId}/summary", authorization);
    }

    [McpServerTool]
    [Description("Registra un nuevo evento de mortalidad (bajas) en un ciclo de producción.")]
    public async Task<string> CreateMortality(
        [Description("ID numérico del ciclo de producción")] int productionCycleId,
        [Description("Fecha del evento (YYYY-MM-DD)")] string mortalityDate,
        [Description("Cantidad de peces muertos")] int deadFishCount,
        [Description("Causa probable (opcional)")] string? cause,
        [Description("Signos observados (opcional)")] string? observedSigns,
        [Description("Observaciones adicionales (opcional)")] string? observations,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        var payload = JsonSerializer.Serialize(new
        {
            productionCycleId,
            mortalityDate,
            deadFishCount,
            cause,
            observedSigns,
            observations
        });

        return await _apiClient.PostAsync("Mortalities", payload, authorization);
    }
}
