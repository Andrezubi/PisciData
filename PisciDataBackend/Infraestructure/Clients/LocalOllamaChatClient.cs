using System.Net.Http.Json;
using System.Text.Json;
using System.Text.Json.Nodes;
using PisciDataBackend.AI;
using PisciDataBackend.Application.DTOs;

namespace PisciDataBackend.Infraestructure.Clients
{
    /// <summary>
    /// Ejecuta conversaciones contra una instancia local de Ollama (/api/chat) con herramientas MCP.
    /// </summary>
    internal sealed class LocalOllamaChatClient
    {
        private const string ChatEndpoint = "api/chat";

        private readonly HttpClient _httpClient;
        private readonly McpToolService _mcpToolService;
        private readonly OllamaOptions _options;

        public LocalOllamaChatClient(HttpClient httpClient, McpToolService mcpToolService, OllamaOptions options)
        {
            _httpClient = httpClient;
            _mcpToolService = mcpToolService;
            _options = options;
        }

        public async Task<(string? Content, string? Error)> SendAsync(
            List<OllamaMessageItem> conversationMessages,
            string authorizationHeader,
            CancellationToken cancellationToken)
        {
            try
            {
                var messages = BuildMessageArray(conversationMessages);
                var tools = await _mcpToolService.GetOllamaToolsAsync(cancellationToken);

                for (var iteration = 0; iteration <= _options.MaxToolIterations; iteration++)
                {
                    var request = new JsonObject
                    {
                        ["model"] = _options.Model,
                        ["messages"] = messages.DeepClone(),
                        ["tools"] = tools.DeepClone(),
                        ["stream"] = false
                    };

                    using var response = await _httpClient.PostAsJsonAsync(ChatEndpoint, request, cancellationToken);
                    if (!response.IsSuccessStatusCode)
                    {
                        var errorBody = await response.Content.ReadAsStringAsync(cancellationToken);
                        return (null, $"Ollama respondió con error HTTP {(int)response.StatusCode}: {errorBody}");
                    }

                    var responseJson = await response.Content.ReadFromJsonAsync<JsonObject>(cancellationToken: cancellationToken);
                    if (responseJson?["message"] is not JsonObject assistantMessage)
                        return (null, "Ollama devolvió una respuesta inválida.");

                    messages.Add(assistantMessage.DeepClone());
                    var toolCalls = assistantMessage["tool_calls"] as JsonArray;
                    if (toolCalls is null || toolCalls.Count == 0)
                    {
                        var content = AiPayloadFormatter.StripThinkTags(assistantMessage["content"]?.GetValue<string>());
                        return string.IsNullOrWhiteSpace(content)
                            ? (null, "Ollama devolvió una respuesta vacía.")
                            : (content, null);
                    }

                    if (iteration == _options.MaxToolIterations)
                        return (null, "Se alcanzó el límite de iteraciones de herramientas MCP.");

                    var toolError = await ExecuteToolCallsAsync(toolCalls, messages, authorizationHeader, cancellationToken);
                    if (toolError is not null) return (null, toolError);
                }

                return (null, "Ollama no pudo completar la conversación.");
            }
            catch (OperationCanceledException)
            {
                return (null, "La solicitud a Ollama fue cancelada o excedió el tiempo límite.");
            }
            catch (HttpRequestException)
            {
                return (null, "No se pudo conectar con Ollama. Verifica que el servicio esté encendido.");
            }
            catch (JsonException ex)
            {
                return (null, $"Error al procesar la respuesta de Ollama: {ex.Message}");
            }
            catch (Exception ex)
            {
                return (null, $"Error al consultar Ollama o ejecutar una herramienta MCP: {ex.Message}");
            }
        }

        private async Task<string?> ExecuteToolCallsAsync(
            JsonArray toolCalls,
            JsonArray messages,
            string authorizationHeader,
            CancellationToken cancellationToken)
        {
            foreach (var toolCall in toolCalls)
            {
                var function = toolCall?["function"] as JsonObject;
                var name = function?["name"]?.GetValue<string>();
                if (string.IsNullOrWhiteSpace(name))
                    return "Ollama solicitó una herramienta sin nombre.";

                var arguments = function?["arguments"] as JsonObject ?? new JsonObject();
                var result = await _mcpToolService.CallToolAsync(name, arguments, authorizationHeader, cancellationToken);
                messages.Add(new JsonObject { ["role"] = "tool", ["content"] = result });
            }
            return null;
        }

        private static JsonArray BuildMessageArray(List<OllamaMessageItem> items)
        {
            var array = new JsonArray();
            foreach (var item in items)
            {
                array.Add(new JsonObject
                {
                    ["role"] = item.Role,
                    ["content"] = item.Content ?? string.Empty
                });
            }
            return array;
        }
    }
}
