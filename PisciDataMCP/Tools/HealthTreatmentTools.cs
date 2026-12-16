using System.ComponentModel;
using System.Text.Json;
using ModelContextProtocol.Protocol;
using ModelContextProtocol.Server;
using PisciDataMCP.Clients;

namespace PisciDataMCP.Tools;

[McpServerToolType]
public class HealthTreatmentTools
{
    private readonly PisciDataApiClient _apiClient;

    public HealthTreatmentTools(PisciDataApiClient apiClient)
    {
        _apiClient = apiClient;
    }

    private static string GetAuthHeader(RequestContext<CallToolRequestParams> context)
    {
        if (context.Params?.Meta is not null &&
            context.Params.Meta.TryGetPropertyValue("authorization", out var authNode))
        {
            return authNode?.GetValue<string>() ?? string.Empty;
        }
        return string.Empty;
    }

    [McpServerTool]
    [Description("Obtiene el historial sanitario y tratamientos registrados en una piscigranja.")]
    public async Task<string> GetHealthTreatmentsByFarm(
        RequestContext<CallToolRequestParams> context,
        [Description("ID de la piscigranja.")] int farmId)
    {
        return await _apiClient.GetAsync($"HealthTreatments/farm/{farmId}", GetAuthHeader(context));
    }

    [McpServerTool]
    [Description("Obtiene el historial sanitario y tratamientos de un ciclo productivo específico.")]
    public async Task<string> GetHealthTreatmentsByCycle(
        RequestContext<CallToolRequestParams> context,
        [Description("ID del ciclo productivo.")] int cycleId)
    {
        return await _apiClient.GetAsync($"HealthTreatments/cycle/{cycleId}", GetAuthHeader(context));
    }

    [McpServerTool]
    [Description("Registra un problema sanitario, síntomas, tratamiento, medicamento y dosis en un ciclo productivo.")]
    public async Task<string> CreateHealthTreatment(
        RequestContext<CallToolRequestParams> context,
        [Description("ID del ciclo productivo afectado.")] int productionCycleId,
        [Description("Título del problema sanitario (ej. Hongos en branquias, Parásitos).")] string problemTitle,
        [Description("Síntomas observados (ej. Letargo, manchas blancas, boqueo).")] string symptoms,
        [Description("Fecha del evento en formato YYYY-MM-DD (opcional; usa fecha actual si se omite).")] string? eventDate = null,
        [Description("Nombre del tratamiento aplicado (opcional).")] string? treatmentName = null,
        [Description("Medicamento o producto aplicado (opcional).")] string? medication = null,
        [Description("Dosis y duración (ej. 2 g/L por 3 días) (opcional).")] string? dosage = null,
        [Description("Severidad: Baja, Media o Alta.")] string severity = "Media",
        [Description("Estado: En tratamiento o Resuelto.")] string status = "En tratamiento",
        [Description("Notas adicionales (opcional).")] string? notes = null)
    {
        var payload = new
        {
            productionCycleId,
            eventDate = string.IsNullOrWhiteSpace(eventDate) ? DateTime.UtcNow.AddHours(-4).ToString("yyyy-MM-dd") : eventDate,
            problemTitle,
            symptoms,
            treatmentName,
            medication,
            dosage,
            severity,
            status,
            notes
        };
        return await _apiClient.PostAsync("HealthTreatments", JsonSerializer.Serialize(payload), GetAuthHeader(context));
    }
}

