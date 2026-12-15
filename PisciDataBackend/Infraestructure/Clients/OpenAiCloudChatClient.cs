using System.Text.Json;
using System.Text.Json.Nodes;
using PisciDataBackend.AI;
using PisciDataBackend.Application.DTOs;

namespace PisciDataBackend.Infraestructure.Clients
{
    /// <summary>
    /// Orquesta conversaciones en la nube (Groq/OpenAI-compatible) con herramientas MCP enrutadas.
    /// </summary>
    internal sealed class OpenAiCloudChatClient
    {
        private const int MaxCloudHistoryMessages = 8;
        private const int RecentUserContextCount = 2;

        private readonly OpenAiCloudTransport _transport;
        private readonly McpToolService _mcpToolService;
        private readonly OllamaOptions _options;
        private readonly ILogger _logger;

        public OpenAiCloudChatClient(
            HttpClient httpClient,
            McpToolService mcpToolService,
            OllamaOptions options,
            ILogger logger)
        {
            _transport = new OpenAiCloudTransport(httpClient, options, logger);
            _mcpToolService = mcpToolService;
            _options = options;
            _logger = logger;
        }

        public async Task<(string? Content, string? Error)> SendAsync(
            List<OllamaMessageItem> conversationMessages,
            string authorizationHeader,
            CancellationToken cancellationToken)
        {
            try
            {
                var (messages, recentUserTexts) = BuildCloudMessages(conversationMessages);
                var compactTools = await LoadRoutedToolsAsync(recentUserTexts, cancellationToken);
                var candidateModels = _transport.BuildCandidateModels();
                var modelIndex = 0;

                for (var iteration = 0; iteration <= _options.MaxToolIterations; iteration++)
                {
                    var (responseJson, error, nextModelIndex) = await _transport.SendWithFallbackAsync(
                        candidateModels, modelIndex, messages, compactTools, cancellationToken);
                    modelIndex = nextModelIndex;
                    if (error is not null) return (null, error);

                    if (responseJson?["choices"]?[0]?["message"] is not JsonObject assistantMessage)
                        return (null, "El proveedor IA devolvió una respuesta inválida.");

                    var toolCalls = assistantMessage["tool_calls"] as JsonArray;
                    if (toolCalls is null || toolCalls.Count == 0)
                    {
                        var content = AiPayloadFormatter.StripThinkTags(assistantMessage["content"]?.GetValue<string>());
                        return string.IsNullOrWhiteSpace(content)
                            ? (null, "El proveedor IA devolvió una respuesta vacía.")
                            : (content, null);
                    }

                    if (iteration == _options.MaxToolIterations)
                        return (null, "Se alcanzó el límite de iteraciones de herramientas MCP.");

                    await AppendToolResultsAsync(assistantMessage, toolCalls, messages, authorizationHeader, cancellationToken);
                }

                return (null, "El asistente no pudo completar la consulta tras múltiples herramientas.");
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

        private async Task AppendToolResultsAsync(
            JsonObject assistantMessage,
            JsonArray toolCalls,
            JsonArray messages,
            string authorizationHeader,
            CancellationToken cancellationToken)
        {
            messages.Add(new JsonObject
            {
                ["role"] = "assistant",
                ["content"] = assistantMessage["content"]?.DeepClone(),
                ["tool_calls"] = toolCalls.DeepClone()
            });

            foreach (var toolCall in toolCalls)
            {
                var callId = toolCall?["id"]?.GetValue<string>() ?? Guid.NewGuid().ToString("N");
                var fn = toolCall?["function"] as JsonObject;
                var name = fn?["name"]?.GetValue<string>();
                if (string.IsNullOrWhiteSpace(name)) continue;

                var args = AiPayloadFormatter.ParseArgumentsNode(fn?["arguments"]);
                string toolResult;
                try
                {
                    var raw = await _mcpToolService.CallToolAsync(name, args, authorizationHeader, cancellationToken);
                    toolResult = AiPayloadFormatter.CompactMcpResult(raw);
                }
                catch (Exception ex)
                {
                    _logger.LogWarning(ex, "Fallo al ejecutar herramienta MCP {ToolName}", name);
                    toolResult = JsonSerializer.Serialize(new { error = ex.Message });
                }

                messages.Add(new JsonObject { ["role"] = "tool", ["tool_call_id"] = callId, ["content"] = toolResult });
            }
        }

        private async Task<JsonArray?> LoadRoutedToolsAsync(IEnumerable<string> recentUserTexts, CancellationToken ct)
        {
            try
            {
                var rawTools = await _mcpToolService.GetOllamaToolsAsync(ct);
                var routed = McpToolRouter.FilterToolsForContext(rawTools, recentUserTexts);
                return AiPayloadFormatter.CompactToolsForCloud(routed);
            }
            catch (Exception ex)
            {
                _logger.LogWarning(ex, "MCP tools no disponibles en modo nube; continuando sin tools.");
                return null;
            }
        }

        private static (JsonArray Messages, List<string> RecentUserTexts) BuildCloudMessages(List<OllamaMessageItem> items)
        {
            var messages = new JsonArray();
            var systemItem = items.FirstOrDefault(m => m.Role.Equals("system", StringComparison.OrdinalIgnoreCase));
            if (systemItem is not null)
                messages.Add(new JsonObject { ["role"] = "system", ["content"] = systemItem.Content ?? string.Empty });

            var recent = items
                .Where(m => !m.Role.Equals("system", StringComparison.OrdinalIgnoreCase))
                .TakeLast(MaxCloudHistoryMessages)
                .ToList();

            foreach (var item in recent)
                messages.Add(new JsonObject { ["role"] = item.Role.ToLowerInvariant(), ["content"] = item.Content ?? string.Empty });

            var recentUsers = recent
                .Where(m => m.Role.Equals("user", StringComparison.OrdinalIgnoreCase))
                .TakeLast(RecentUserContextCount)
                .Select(m => m.Content ?? string.Empty)
                .ToList();

            return (messages, recentUsers);
        }
    }
}
