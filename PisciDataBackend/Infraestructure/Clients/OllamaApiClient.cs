
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using System.Text.Json.Nodes;
using Microsoft.Extensions.Options;
using PisciDataBackend.AI;
using PisciDataBackend.Application.DTOs;

namespace PisciDataBackend.Infraestructure.Clients
{
    public class OllamaApiClient
    {
        private readonly HttpClient _httpClient;
        private readonly McpToolService _mcpToolService;
        private readonly OllamaOptions _options;

        private const string ChatEndpoint = "api/chat";
        private const string OpenAiChatEndpoint = "chat/completions";

        // Kept as a normal user message at the end of the payload: a "system"
        // message would replace the Modelfile prompt, and rules placed at the
        // start of a long tool-call conversation tend to be ignored by 4B models.
        private static string BuildFinalReminder() =>
            $"REGLAS FINALES (fecha: {DateTime.UtcNow:yyyy-MM-dd}): " +
            "responde en el idioma del usuario, solo lo que pregunta, breve y preciso; " +
            "no uses encabezados Markdown de nivel 1 (#) ni de nivel 2 (##); " +
            "usa únicamente los datos obtenidos por las herramientas, sin inventarlos.";

        // The OpenAI-compatible provider has no Modelfile, so it needs its own
        // system prompt. Keep these rules aligned with the root Modelfile.
        private const string CloudSystemPrompt =
            "Eres PisciData, asistente operativo de piscigranjas. " +
            "Responde en el idioma del usuario, de forma breve, directa y precisa, solo lo que pregunta. " +
            "Para datos del sistema usa las herramientas disponibles; nunca inventes registros ni cálculos de comida. " +
            "No uses encabezados Markdown de nivel 1 (#) ni de nivel 2 (##); ###, negritas, viñetas y tablas son permitidos.";

        public OllamaApiClient(
            HttpClient httpClient,
            McpToolService mcpToolService,
            IOptions<OllamaOptions> options)
        {
            _httpClient = httpClient;
            _mcpToolService = mcpToolService;
            _options = options.Value;
        }

        public async Task<(string? Content, string? Error)> ChatAsync(List<OllamaMessageItem> conversationMessages,string authorizationHeader,CancellationToken cancellationToken = default)
        {
            if (!string.IsNullOrWhiteSpace(_options.ApiKey))
            {
                return await ChatOpenAiCompatibleAsync(conversationMessages, cancellationToken);
            }

            try
            {
                // Convert the existing conversation history to Ollama messages.
                var messages = new JsonArray();

                foreach (var item in conversationMessages)
                {
                    messages.Add(new JsonObject
                    {
                        ["role"] = item.Role,
                        ["content"] = item.Content ?? string.Empty
                    });
                }

                // Discover the available MCP tools.
                var tools = await _mcpToolService.GetOllamaToolsAsync(
                    cancellationToken);

                // Execute the Ollama <-> MCP tool-calling loop.
                for (var iteration = 0;
                     iteration <= _options.MaxToolIterations;
                     iteration++)
                {
                    var requestMessages = messages.DeepClone()!.AsArray();
                    requestMessages.Add(new JsonObject
                    {
                        ["role"] = "user",
                        ["content"] = BuildFinalReminder()
                    });

                    var request = new JsonObject
                    {
                        ["model"] = _options.Model,
                        ["messages"] = requestMessages,
                        ["tools"] = tools.DeepClone(),
                        ["stream"] = false,
                        ["think"] = true,
                        ["options"] = new JsonObject
                        {
                            ["num_ctx"] = 16384,
                            ["num_predict"] = -1
                        }
                    };

                    using var response = await _httpClient.PostAsJsonAsync(
                        ChatEndpoint,
                        request,
                        cancellationToken);

                    if (!response.IsSuccessStatusCode)
                    {
                        var errorBody = await response.Content.ReadAsStringAsync(
                            cancellationToken);

                        return (null,
                            $"Ollama respondió con error HTTP " +
                            $"{(int)response.StatusCode}: {errorBody}");
                    }

                    var responseJson =
                        await response.Content.ReadFromJsonAsync<JsonObject>(
                            cancellationToken: cancellationToken);

                    var assistantMessage =
                        responseJson?["message"] as JsonObject;

                    if (assistantMessage is null)
                    {
                        return (null,
                            "Ollama devolvió una respuesta inválida.");
                    }

                    // Keep the assistant response, including its tool calls, but drop prior thinking to save context.
                    var assistantHistoryMessage = assistantMessage.DeepClone()!.AsObject();
                    assistantHistoryMessage.Remove("thinking");
                    messages.Add(assistantHistoryMessage);

                    var toolCalls =
                        assistantMessage["tool_calls"] as JsonArray;

                    // No more tool calls: Ollama has produced its final answer.
                    if (toolCalls is null || toolCalls.Count == 0)
                    {
                        var content =
                            assistantMessage["content"]?.GetValue<string>();

                        if (string.IsNullOrWhiteSpace(content))
                        {
                            var doneReason = responseJson?["done_reason"]?.GetValue<string>();
                            var promptTokens = responseJson?["prompt_eval_count"]?.GetValue<int>();
                            var evalTokens = responseJson?["eval_count"]?.GetValue<int>();

                            var details = new List<string>();
                            if (!string.IsNullOrWhiteSpace(doneReason))
                                details.Add($"done_reason: {doneReason}");
                            if (promptTokens.HasValue)
                                details.Add($"prompt_tokens: {promptTokens.Value}");
                            if (evalTokens.HasValue)
                                details.Add($"eval_tokens: {evalTokens.Value}");

                            var detail = details.Count == 0
                                ? string.Empty
                                : $" ({string.Join(", ", details)})";

                            return (null,
                                $"Ollama devolvió una respuesta vacía{detail}.");
                        }

                        return (content, null);
                    }

                    if (iteration == _options.MaxToolIterations)
                    {
                        return (null,
                            "Se alcanzó el límite de iteraciones de herramientas MCP.");
                    }

                    // Execute every tool requested by Ollama.
                    foreach (var toolCall in toolCalls)
                    {
                        var function =
                            toolCall?["function"] as JsonObject;

                        var name =
                            function?["name"]?.GetValue<string>();

                        if (string.IsNullOrWhiteSpace(name))
                        {
                            return (null,
                                "Ollama solicitó una herramienta sin nombre.");
                        }

                        var arguments =
                            function?["arguments"] as JsonObject
                            ?? new JsonObject();

                        var toolResult = await _mcpToolService.CallToolAsync(name,arguments,authorizationHeader,cancellationToken);

                        // Return the MCP result to Ollama.
                        messages.Add(new JsonObject
                        {
                            ["role"] = "tool",
                            ["content"] = toolResult
                        });
                    }
                }

                return (null,
                    "Ollama no pudo completar la conversación.");
            }
            catch (OperationCanceledException)
            {
                return (null,
                    "La solicitud a Ollama fue cancelada o excedió el tiempo límite.");
            }
            catch (HttpRequestException)
            {
                return (null,
                    "No se pudo conectar con Ollama. Verifica que el servicio esté encendido.");
            }
            catch (JsonException ex)
            {
                return (null,
                    $"Error al procesar la respuesta de Ollama: {ex.Message}");
            }
            catch (Exception ex)
            {
                return (null,
                    $"Error al consultar Ollama o ejecutar una herramienta MCP: {ex.Message}");
            }
        }

        private async Task<(string? Content, string? Error)> ChatOpenAiCompatibleAsync(
            List<OllamaMessageItem> conversationMessages,
            CancellationToken cancellationToken)
        {
            try
            {
                var messages = new JsonArray
                {
                    new JsonObject
                    {
                        ["role"] = "system",
                        ["content"] = CloudSystemPrompt
                    }
                };
                foreach (var item in conversationMessages)
                {
                    if (string.Equals(item.Role, "system", StringComparison.OrdinalIgnoreCase))
                        continue;

                    messages.Add(new JsonObject
                    {
                        ["role"] = item.Role,
                        ["content"] = item.Content ?? string.Empty
                    });
                }
                messages.Add(new JsonObject
                {
                    ["role"] = "user",
                    ["content"] = BuildFinalReminder()
                });

                var payload = new JsonObject
                {
                    ["model"] = _options.Model,
                    ["messages"] = messages,
                    ["temperature"] = 0.4
                };

                using var request = new HttpRequestMessage(HttpMethod.Post, OpenAiChatEndpoint)
                {
                    Content = JsonContent.Create(payload)
                };
                request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", _options.ApiKey!.Trim());

                using var response = await _httpClient.SendAsync(request, cancellationToken);
                if (!response.IsSuccessStatusCode)
                {
                    var errorBody = await response.Content.ReadAsStringAsync(cancellationToken);
                    return (null, $"El proveedor IA respondió con HTTP {(int)response.StatusCode}: {errorBody}");
                }

                var json = await response.Content.ReadFromJsonAsync<JsonObject>(cancellationToken: cancellationToken);
                var content = json?["choices"]?[0]?["message"]?["content"]?.GetValue<string>();
                if (string.IsNullOrWhiteSpace(content))
                    return (null, "El proveedor IA devolvió una respuesta vacía.");

                return (content, null);
            }
            catch (OperationCanceledException)
            {
                return (null, "La solicitud al proveedor IA excedió el tiempo límite.");
            }
            catch (Exception ex)
            {
                return (null, $"Error al conectar con el proveedor IA: {ex.Message}");
            }
        }
    }
}
