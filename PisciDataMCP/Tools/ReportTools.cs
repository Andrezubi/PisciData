using ModelContextProtocol.Protocol;
using ModelContextProtocol.Server;
using PisciDataMCP.Clients;
using System.ComponentModel;

namespace PisciDataMCP.Tools;

/// <summary>
/// Herramientas MCP para consultar reportes ejecutivos y KPIs en tiempo real de una granja.
/// </summary>
public class ReportTools
{
    private readonly PisciDataApiClient _apiClient;

    public ReportTools(PisciDataApiClient apiClient)
    {
        _apiClient = apiClient;
    }

    private static string? GetAuthorization(
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = context.Params?
            .Meta?["authorization"]?
            .GetValue<string>();

        if (string.IsNullOrWhiteSpace(authorization) ||
            !authorization.StartsWith(
                "Bearer ", StringComparison.OrdinalIgnoreCase))
        {
            return null;
        }

        return authorization;
    }

    [McpServerTool]
    [Description("Obtiene el reporte ejecutivo y KPIs en tiempo real de una granja piscícola: biomasa estimada en kg, peces activos, ciclos activos, tasa de mortalidad, FCR estimado, alertas de stock bajo, última medición de calidad de agua, tareas pendientes/completadas y diagnóstico operativo.")]
    public async Task<string> GetFarmReport(
        RequestContext<CallToolRequestParams> context,
        [Description("ID numérico de la granja piscícola")] int farmId)
    {
        var authorization = GetAuthorization(context);

        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Reports/farm/{farmId}", authorization);
    }
}

