using System.Globalization;
using System.Text.Json.Nodes;
using System.Text.RegularExpressions;

namespace PisciDataBackend.Infraestructure.Clients
{
    /// <summary>
    /// Formatea payloads, compacta esquemas/respuestas MCP y limpia salidas del LLM.
    /// </summary>
    internal static class AiPayloadFormatter
    {
        private const int MaxToolDescriptionLength = 110;
        private const int MaxParamDescriptionLength = 60;
        private const int MaxMcpResultLength = 3500;
        private const int MaxAutoRetryDelaySeconds = 8;
        private const int RateLimitRetryBufferMs = 350;

        public static JsonArray CompactToolsForCloud(JsonArray rawTools)
        {
            var compact = new JsonArray();
            foreach (var node in rawTools)
            {
                if (node is not JsonObject toolObj || toolObj["function"] is not JsonObject fn)
                    continue;

                var desc = Truncate(fn["description"]?.GetValue<string>() ?? string.Empty, MaxToolDescriptionLength, ".");
                var parameters = (fn["parameters"]?.DeepClone() as JsonObject) ?? new JsonObject { ["type"] = "object" };
                CompactParameterDescriptions(parameters);

                compact.Add(new JsonObject
                {
                    ["type"] = "function",
                    ["function"] = new JsonObject
                    {
                        ["name"] = fn["name"]?.GetValue<string>() ?? string.Empty,
                        ["description"] = desc,
                        ["parameters"] = parameters
                    }
                });
            }
            return compact;
        }

        public static string CompactMcpResult(string rawResult)
        {
            try
            {
                if (JsonNode.Parse(rawResult) is JsonObject root &&
                    root["content"] is JsonArray contentArr && contentArr.Count > 0)
                {
                    var joined = string.Join("\n", contentArr
                        .OfType<JsonObject>()
                        .Select(c => c["text"]?.GetValue<string>())
                        .Where(t => !string.IsNullOrWhiteSpace(t)));

                    if (!string.IsNullOrWhiteSpace(joined))
                        return Truncate(joined, MaxMcpResultLength);
                }
            }
            catch
            {
                // Conservar rawResult si no es JSON envolvente
            }

            return Truncate(rawResult, MaxMcpResultLength);
        }

        public static JsonObject ParseArgumentsNode(JsonNode? rawArgs)
        {
            if (rawArgs is JsonObject obj)
                return (JsonObject)obj.DeepClone();

            if (rawArgs is JsonValue val && val.TryGetValue<string>(out var jsonStr) && !string.IsNullOrWhiteSpace(jsonStr))
            {
                try
                {
                    if (JsonNode.Parse(jsonStr) is JsonObject parsed)
                        return parsed;
                }
                catch
                {
                    // Ignorar JSON malformado
                }
            }

            return new JsonObject();
        }

        public static bool TryParseShortRetryDelayMs(string errorBody, out int delayMs)
        {
            delayMs = 0;
            var match = Regex.Match(errorBody, @"try again in\s+(\d+(?:\.\d+)?)s", RegexOptions.IgnoreCase);
            if (!match.Success) return false;
            if (!double.TryParse(match.Groups[1].Value, CultureInfo.InvariantCulture, out var seconds))
                return false;
            if (seconds <= 0 || seconds > MaxAutoRetryDelaySeconds) return false;

            delayMs = (int)Math.Ceiling(seconds * 1000.0) + RateLimitRetryBufferMs;
            return true;
        }

        public static string StripThinkTags(string? raw)
        {
            if (string.IsNullOrWhiteSpace(raw)) return string.Empty;
            return Regex.Replace(raw, @"<think>[\s\S]*?</think>", string.Empty, RegexOptions.IgnoreCase).Trim();
        }

        private static void CompactParameterDescriptions(JsonObject parameters)
        {
            if (parameters["properties"] is not JsonObject props) return;

            foreach (var kv in props)
            {
                if (kv.Value is JsonObject propObj &&
                    propObj["description"] is JsonValue dVal &&
                    dVal.TryGetValue<string>(out var pDesc) &&
                    pDesc.Length > MaxParamDescriptionLength)
                {
                    propObj["description"] = pDesc[..MaxParamDescriptionLength].TrimEnd();
                }
            }
        }

        private static string Truncate(string text, int maxLength, string suffix = "") =>
            text.Length > maxLength ? text[..maxLength].TrimEnd() + suffix : text;
    }
}
