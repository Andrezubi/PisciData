using ModelContextProtocol.Protocol;
using ModelContextProtocol.Server;
using PisciDataMCP.Clients;
using System.ComponentModel;
using System.Text.Json;

namespace PisciDataMCP.Tools;

/// <summary>
/// Herramientas MCP para la consulta y registro de mediciones de Calidad de Agua.
/// </summary>
public class WaterQualityTools
{
    private readonly PisciDataApiClient _apiClient;

    public WaterQualityTools(PisciDataApiClient apiClient)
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
    [Description("Obtiene el historial de mediciones de calidad de agua de una granja específica.")]
    public async Task<string> GetWaterQualityByFarm(
        [Description("ID numérico de la granja")] int farmId,
        [Description("Fecha inicial opcional (YYYY-MM-DD)")] string? from,
        [Description("Fecha final opcional (YYYY-MM-DD)")] string? to,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        var queryParts = new List<string>();
        if (!string.IsNullOrWhiteSpace(from)) queryParts.Add($"from={Uri.EscapeDataString(from)}");
        if (!string.IsNullOrWhiteSpace(to)) queryParts.Add($"to={Uri.EscapeDataString(to)}");
        var query = queryParts.Count > 0 ? "?" + string.Join("&", queryParts) : string.Empty;

        return await _apiClient.GetAsync($"WaterQuality/farm/{farmId}{query}", authorization);
    }

    [McpServerTool]
    [Description("Obtiene el historial de mediciones de calidad de agua de un estanque específico.")]
    public async Task<string> GetWaterQualityByPond(
        [Description("ID numérico del estanque")] int pondId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"WaterQuality/pond/{pondId}/history", authorization);
    }

    [McpServerTool]
    [Description("Obtiene la medición más reciente y el resumen de calidad de agua de un estanque.")]
    public async Task<string> GetLatestWaterQualityByPond(
        [Description("ID numérico del estanque")] int pondId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"WaterQuality/pond/{pondId}/summary", authorization);
    }

    [McpServerTool]
    [Description("Obtiene las tablas de referencia de calidad de agua (rangos óptimos, precaución y críticos).")]
    public async Task<string> GetWaterQualityReferences(RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync("WaterQuality/references", authorization);
    }

    [McpServerTool]
    [Description("Registra una nueva medición de calidad de agua para un estanque o ciclo productivo activo.")]
    public async Task<string> CreateWaterQuality(
        [Description("ID numérico del estanque")] int pondId,
        [Description("ID numérico del ciclo de producción activo")] int productionCycleId,
        [Description("Fecha de medición (YYYY-MM-DD)")] string measurementDate,
        [Description("Hora de medición (HH:mm:ss o HH:mm)")] string measurementTime,
        [Description("Temperatura del agua en °C (opcional)")] decimal? temperatureC,
        [Description("Nivel de pH (opcional)")] decimal? ph,
        [Description("Oxígeno disuelto en mg/L (opcional)")] decimal? dissolvedOxygen,
        [Description("Transparencia en cm (opcional)")] decimal? transparencyCm,
        [Description("Observaciones opcionales")] string? observations,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        var payload = JsonSerializer.Serialize(new
        {
            pondId,
            productionCycleId,
            measurementDate,
            measurementTime,
            temperatureC,
            ph,
            dissolvedOxygen,
            transparencyCm,
            observations
        });

        return await _apiClient.PostAsync("WaterQuality", payload, authorization);
    }
}
