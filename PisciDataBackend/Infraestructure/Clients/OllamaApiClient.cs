using Microsoft.Extensions.Options;
using PisciDataBackend.AI;
using PisciDataBackend.Application.DTOs;

namespace PisciDataBackend.Infraestructure.Clients
{
    /// <summary>
    /// Fachada de chat IA: enruta a proveedor OpenAI-compatible (Groq Cloud) cuando hay ApiKey,
    /// o a instancia local de Ollama en caso contrario.
    /// </summary>
    public class OllamaApiClient
    {
        private readonly OllamaOptions _options;
        private readonly LocalOllamaChatClient _localClient;
        private readonly OpenAiCloudChatClient _cloudClient;

        public OllamaApiClient(
            HttpClient httpClient,
            McpToolService mcpToolService,
            IOptions<OllamaOptions> options,
            ILogger<OllamaApiClient> logger)
        {
            _options = options.Value;
            _localClient = new LocalOllamaChatClient(httpClient, mcpToolService, _options);
            _cloudClient = new OpenAiCloudChatClient(httpClient, mcpToolService, _options, logger);
        }

        public Task<(string? Content, string? Error)> ChatAsync(
            List<OllamaMessageItem> conversationMessages,
            string authorizationHeader,
            CancellationToken cancellationToken = default)
        {
            return !string.IsNullOrWhiteSpace(_options.ApiKey)
                ? _cloudClient.SendAsync(conversationMessages, authorizationHeader, cancellationToken)
                : _localClient.SendAsync(conversationMessages, authorizationHeader, cancellationToken);
        }
    }
}
