using ModelContextProtocol.Protocol;
using ModelContextProtocol.Server;
using PisciDataMCP.Clients;
using System.ComponentModel;
using System.Text.Json;

namespace PisciDataMCP.Tools;

/// <summary>
/// Herramientas MCP para la consulta, creación y actualización (incluyendo completar) de Tareas operativas.
/// </summary>
public class TaskTools
{
    private readonly PisciDataApiClient _apiClient;

    public TaskTools(PisciDataApiClient apiClient)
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
    [Description("Obtiene todas las tareas del usuario autenticado.")]
    public async Task<string> GetTasks(RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync("Tasks", authorization);
    }

    [McpServerTool]
    [Description("Obtiene todas las tareas de una granja específica.")]
    public async Task<string> GetTasksByFarm(
        [Description("ID numérico de la granja")] int farmId,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.GetAsync($"Tasks/farm/{farmId}", authorization);
    }

    [McpServerTool]
    [Description("Crea una nueva tarea operativa en una granja (opcionalmente asociada a un estanque).")]
    public async Task<string> CreateTask(
        [Description("ID numérico de la granja")] int farmId,
        [Description("ID numérico del estanque (opcional)")] int? pondId,
        [Description("Título de la tarea")] string title,
        [Description("Descripción opcional")] string? description,
        [Description("Fecha programada en formato ISO (ej. 2026-12-01T09:00:00), opcional")] string? scheduledDate,
        [Description("Prioridad: Alta, Normal o Baja (por defecto Normal)")] string? priority,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        var payload = JsonSerializer.Serialize(new
        {
            farmId,
            pondId,
            title,
            description,
            scheduledDate,
            priority = string.IsNullOrWhiteSpace(priority) ? "Normal" : priority
        });

        return await _apiClient.PostAsync("Tasks", payload, authorization);
    }

    [McpServerTool]
    [Description("Actualiza los datos de una tarea existente, incluyendo título, descripción, fecha programada, prioridad o estado completado.")]
    public async Task<string> UpdateTask(
        [Description("ID numérico de la tarea")] int id,
        [Description("ID numérico del estanque (opcional)")] int? pondId,
        [Description("Título de la tarea")] string title,
        [Description("Descripción opcional")] string? description,
        [Description("Fecha programada en formato ISO (opcional)")] string? scheduledDate,
        [Description("Prioridad: Alta, Normal o Baja")] string priority,
        [Description("Indica si la tarea está completada (true/false)")] bool completed,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        var payload = JsonSerializer.Serialize(new
        {
            pondId,
            title,
            description,
            scheduledDate,
            priority,
            completed
        });

        return await _apiClient.PutAsync($"Tasks/{id}", payload, authorization);
    }

    [McpServerTool]
    [Description("Alterna el estado de completado de una tarea (si está pendiente la marca como completada y viceversa).")]
    public async Task<string> ToggleTaskCompletion(
        [Description("ID numérico de la tarea")] int id,
        RequestContext<CallToolRequestParams> context)
    {
        var authorization = GetAuthorization(context);
        if (authorization is null)
            return "{\"error\":\"No se recibió la autenticación de la sesión.\"}";

        return await _apiClient.PatchAsync($"Tasks/{id}/toggle", null, authorization);
    }
}
