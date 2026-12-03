using ModelContextProtocol.Protocol;
using ModelContextProtocol.Server;
using PisciDataMCP.Clients;
using System.ComponentModel;
using System.Text.Json;

namespace PisciDataMCP.Tools;

/// <summary>
/// Herramientas MCP para la consulta de Muestreos Biométricos.
/// Permite al modelo de IA analizar el crecimiento real de los peces, biomasa y ración diaria calculada.
/// </summary>
public class BiometricTools
{
    private readonly PisciDataApiClient _apiClient;

    public BiometricTools(PisciDataApiClient apiClient)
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
    [Description("Obtiene el historial de todos los muestreos biométricos registrados en el sistema.")]
    public async Task<string> GetBiometrics(RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);

        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync("Biometrics",authorization);
    }

    [McpServerTool]
    [Description("Obtiene los detalles de un muestreo biométrico específico por ID (peso promedio en gramos, biomasa total estimada en kg, ración recomendada y estado de salud).")]
    public async Task<string> GetBiometricById(
        [Description("Identificador numérico único del registro biométrico")] int id,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);

        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Biometrics/{id}", authorization);
    }

    [McpServerTool]
    [Description("Obtiene todos los registros biométricos (con sus muestras) de un ciclo de producción específico.")]
    public async Task<string> GetBiometricsByCycle(
        [Description("ID numérico del ciclo de producción")] int productionCycleId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);

        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Biometrics/cycle/{productionCycleId}", authorization);
    }

    [McpServerTool]
    [Description("Obtiene el contexto poblacional (peces iniciales, bajas, cosechados y peces actuales) y las reglas de alimentación por peso para un ciclo de producción.")]
    public async Task<string> GetBiometricCycleContext(
        [Description("ID numérico del ciclo de producción")] int productionCycleId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);

        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Biometrics/cycle/{productionCycleId}/context", authorization);
    }

    [McpServerTool]
    [Description("Registra una nueva biometría para un ciclo productivo activo a partir de muestras (balde con agua, balde con peces y conteo de peces). El backend calcula automáticamente el peso promedio, la biomasa y el alimento diario recomendado.")]
    public async Task<string> CreateBiometric(
        [Description("ID numérico del ciclo de producción activo")] int productionCycleId,
        [Description("Fecha de medición en formato YYYY-MM-DD")] string measurementDate,
        [Description("Arreglo JSON de muestras, cada una con bucketWaterWeightKg, bucketWithFishWeightKg y fishCount. Ej: [{\"bucketWaterWeightKg\":5.2,\"bucketWithFishWeightKg\":8.4,\"fishCount\":25}]")] string samplesJson,
        [Description("Estado de salud de los peces (ej. 'Saludable', 'En observación', 'Alerta')")] string? healthStatus,
        [Description("Observaciones adicionales opcionales")] string? observations,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);

        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        JsonElement samplesElement;
        try
        {
            samplesElement = JsonSerializer.Deserialize<JsonElement>(samplesJson);
            if (samplesElement.ValueKind != JsonValueKind.Array || samplesElement.GetArrayLength() == 0)
                return "{\"error\":\"samplesJson debe ser un arreglo JSON con al menos una muestra.\"}";
        }
        catch
        {
            return "{\"error\":\"samplesJson no tiene un formato JSON válido.\"}";
        }

        var payload = JsonSerializer.Serialize(new
        {
            productionCycleId,
            measurementDate,
            healthStatus,
            observations,
            samples = samplesElement
        });

        return await _apiClient.PostAsync("Biometrics", payload, authorization);
    }
}
