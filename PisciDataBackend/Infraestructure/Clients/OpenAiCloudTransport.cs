using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json.Nodes;
using PisciDataBackend.AI;

namespace PisciDataBackend.Infraestructure.Clients
{
    /// <summary>
    /// Transporte HTTP para proveedores OpenAI-compatible (Groq Cloud):
    /// arma payloads, rota modelos ante 413/429/404 y reintenta silenciosamente esperas cortas de 429.
    /// </summary>
    internal sealed class OpenAiCloudTransport
    {
        private const string ChatEndpoint = "chat/completions";
        private const double DefaultTemperature = 0.3;

        private static readonly string[] FallbackModels =
        [
            "meta-llama/llama-4-scout-17b-16e-instruct",
            "llama-3.3-70b-versatile",
            "llama-3.1-8b-instant",
            "openai/gpt-oss-20b"
        ];

        private readonly HttpClient _httpClient;
        private readonly OllamaOptions _options;
        private readonly ILogger _logger;

        public OpenAiCloudTransport(HttpClient httpClient, OllamaOptions options, ILogger logger)
        {
            _httpClient = httpClient;
            _options = options;
            _logger = logger;
        }

        public List<string> BuildCandidateModels()
        {
            var list = new List<string>();
            if (!string.IsNullOrWhiteSpace(_options.Model))
                list.Add(_options.Model.Trim());

            foreach (var model in FallbackModels)
            {
                if (!list.Contains(model, StringComparer.OrdinalIgnoreCase))
                    list.Add(model);
            }
            return list;
        }

        public async Task<(JsonObject? Json, string? Error, int ModelIndex)> SendWithFallbackAsync(
            List<string> models,
            int startIndex,
            JsonArray messages,
            JsonArray? tools,
            CancellationToken cancellationToken)
        {
            var index = startIndex;
            while (index < models.Count)
            {
                var payload = BuildPayload(models[index], messages, tools);
                var (json, statusCode, errorBody) = await PostOnceAsync(payload, cancellationToken);
                if (json is not null) return (json, null, index);

                if (statusCode is 413 or 429 or 404 && index + 1 < models.Count)
                {
                    _logger.LogWarning("Modelo {Model} respondió {Status}; rotando a {Next}", models[index], statusCode, models[index + 1]);
                    index++;
                    continue;
                }

                if (statusCode == 429 && AiPayloadFormatter.TryParseShortRetryDelayMs(errorBody, out var delayMs))
                {
                    await Task.Delay(delayMs, cancellationToken);
                    var (retryJson, retryStatus, retryBody) = await PostOnceAsync(payload, cancellationToken);
                    if (retryJson is not null) return (retryJson, null, index);
                    return (null, $"El proveedor IA respondió con HTTP {retryStatus}: {retryBody}", index);
                }

                return (null, $"El proveedor IA respondió con HTTP {statusCode}: {errorBody}", index);
            }

            return (null, "Límite temporal de tokens alcanzado. Espera unos segundos e intenta de nuevo.", index);
        }

        private async Task<(JsonObject? Json, int StatusCode, string ErrorBody)> PostOnceAsync(
            JsonObject payload,
            CancellationToken cancellationToken)
        {
            using var request = new HttpRequestMessage(HttpMethod.Post, ChatEndpoint) { Content = JsonContent.Create(payload) };
            request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", _options.ApiKey!.Trim());

            using var response = await _httpClient.SendAsync(request, cancellationToken);
            if (response.IsSuccessStatusCode)
            {
                var json = await response.Content.ReadFromJsonAsync<JsonObject>(cancellationToken: cancellationToken);
                return (json, (int)response.StatusCode, string.Empty);
            }

            var body = await response.Content.ReadAsStringAsync(cancellationToken);
            return (null, (int)response.StatusCode, body);
        }

        private static JsonObject BuildPayload(string model, JsonArray messages, JsonArray? tools)
        {
            var payload = new JsonObject
            {
                ["model"] = model,
                ["messages"] = messages.DeepClone(),
                ["temperature"] = DefaultTemperature
            };
            if (tools is not null && tools.Count > 0)
            {
                payload["tools"] = tools.DeepClone();
                payload["tool_choice"] = "auto";
            }
            return payload;
        }
    }
}
