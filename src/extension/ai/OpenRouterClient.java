package extension.ai;

import extension.util.ConfigLoader;
import extension.util.RateLimiter;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * OpenRouterClient – Handles all HTTP communication with the OpenRouter API.
 *
 * Uses Java 11+ {@link HttpClient} (no external HTTP libraries).
 * JSON is built and parsed with lightweight string operations – no Jackson/Gson
 * needed for this single, well-known request/response schema.
 *
 * Endpoint : POST https://openrouter.ai/api/v1/chat/completions
 * Model    : openai/gpt-4o-mini
 *
 * Public API
 * ----------
 * {@link #sendPrompt(String)}  – generic: send any prompt, get back the reply
 *
 * The three feature-specific helper methods that existed in v1.0 have been
 * removed; each dialog now builds its own prompt and calls {@code sendPrompt}.
 */
public class OpenRouterClient {

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final String MODEL   = "openai/gpt-4o-mini";

    /** Total timeout for the HTTP round-trip (connect + server think + read). */
    private static final Duration TIMEOUT = Duration.ofSeconds(90);

    // -------------------------------------------------------------------------
    // Fields
    // -------------------------------------------------------------------------

    /** Shared, thread-safe HttpClient – reuse across multiple calls. */
    private final HttpClient httpClient;

    /** OpenRouter API key, loaded once from config.properties. */
    private final String apiKey;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Create a client, reading the API key from {@code config.properties}.
     *
     * @throws IllegalStateException if the key is missing or blank
     */
    public OpenRouterClient() {
        this.apiKey = ConfigLoader.getApiKey();

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                "OPENROUTER_API_KEY is not set in config.properties.\n"
              + "Please add: OPENROUTER_API_KEY=your_key_here"
            );
        }

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Send {@code prompt} to the AI and return its plain-text reply.
     *
     * This is the single generic entry-point used by all three feature dialogs.
     * Each dialog constructs its own detailed prompt before calling here.
     *
     * @param prompt the fully-formed user prompt
     * @return the AI's reply text
     * @throws IOException          on network or I/O errors
     * @throws InterruptedException if the calling thread is interrupted
     * @throws RuntimeException     if the API returns a non-200 status
     */
    public String sendPrompt(String prompt) throws IOException, InterruptedException {
        if (!RateLimiter.tryAcquire()) {
            long wait = RateLimiter.secondsUntilReset();
            throw new RuntimeException(
                "Rate limit reached (" + RateLimiter.getMaxRequests()
              + " requests per " + RateLimiter.getWindowSeconds() + "s).\n"
              + "Please wait " + wait + " second(s) and try again."
            );
        }
        String body    = buildRequestBody(prompt);
        String rawJson = sendRequest(body);
        return parseResponse(rawJson);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Serialise the prompt into the OpenRouter chat-completions request body.
     *
     * The content string is JSON-escaped via {@link #escapeJson(String)} so
     * newlines, quotes and backslashes in user code do not break the JSON.
     *
     * @param prompt the user prompt
     * @return JSON string, ready to POST
     */
    private String buildRequestBody(String prompt) {
        String ep = escapeJson(prompt);
        return "{"
             + "\"model\":\"" + MODEL + "\","
             + "\"max_tokens\":2000,"
             + "\"messages\":["
             +   "{\"role\":\"system\",\"content\":\"You are a helpful Java tutor assisting "
             +   "beginner students. Be clear, accurate, and educational.\"},"
             +   "{\"role\":\"user\",\"content\":\"" + ep + "\"}"
             + "]}";
    }

    /**
     * Execute the HTTP POST and return the raw response body.
     *
     * @param jsonBody serialised request
     * @return raw JSON response from the server
     * @throws IOException          on transport errors
     * @throws InterruptedException if interrupted while waiting
     * @throws RuntimeException     on non-200 HTTP status
     */
    private String sendRequest(String jsonBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(TIMEOUT)
                .header("Content-Type",  "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .header("HTTP-Referer",  "https://bluej-ai-assistant")
                .header("X-Title",       "BlueJ AI Assistant")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                "OpenRouter API returned HTTP " + response.statusCode()
              + ":\n" + response.body()
            );
        }

        return response.body();
    }

    /**
     * Extract the assistant's reply text from the OpenRouter JSON response.
     *
     * Parses the well-known shape:
     * <pre>{ "choices": [{ "message": { "content": "…" } }] }</pre>
     *
     * Uses character-by-character scanning to correctly un-escape the JSON
     * string (handles {@code \n}, {@code \t}, {@code \\}, {@code \"}).
     *
     * @param json raw response JSON
     * @return extracted, un-escaped content string
     * @throws RuntimeException if the expected fields are absent
     */
    private String parseResponse(String json) {
        // Find the "message" object inside "choices[0]"
        int msgIdx = json.indexOf("\"message\"");
        if (msgIdx == -1) {
            throw new RuntimeException(
                "Unexpected API response – 'message' field not found.\n\nRaw:\n" + json);
        }

        int contentIdx = json.indexOf("\"content\"", msgIdx);
        if (contentIdx == -1) {
            throw new RuntimeException(
                "Unexpected API response – 'content' field not found.\n\nRaw:\n" + json);
        }

        // Skip past  "content":  <whitespace>  "
        int openQuote = json.indexOf('"', contentIdx + 9);  // 9 = len("content")
        if (openQuote == -1) {
            throw new RuntimeException("Malformed 'content' value in API response.");
        }
        openQuote++; // move past the opening quote

        // Scan to closing quote, honouring escape sequences
        StringBuilder sb = new StringBuilder();
        int i = openQuote;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                switch (json.charAt(i + 1)) {
                    case 'n'  -> sb.append('\n');
                    case 't'  -> sb.append('\t');
                    case 'r'  -> sb.append('\r');
                    case '"'  -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case 'u'  -> {
                        // JSON unicode escape sequence: backslash-u followed by 4 hex digits
                        if (i + 5 < json.length()) {
                            String hex = json.substring(i + 2, i + 6);
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                                i += 6;
                                continue;
                            } catch (NumberFormatException ignored) {}
                        }
                        sb.append('\\');
                    }
                    default   -> sb.append(json.charAt(i + 1));
                }
                i += 2;
            } else if (c == '"') {
                break;   // end of content string
            } else {
                sb.append(c);
                i++;
            }
        }

        return sb.toString().trim();
    }

    /**
     * Escape a plain Java string for safe embedding as a JSON string value.
     *
     * @param text raw text
     * @return JSON-safe string (no surrounding quotes added)
     */
    private String escapeJson(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n",  "\\n")
                .replace("\r",  "\\r")
                .replace("\t",  "\\t");
    }
}
