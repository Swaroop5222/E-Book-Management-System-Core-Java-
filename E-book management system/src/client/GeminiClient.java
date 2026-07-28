package client;

import config.AppConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * GeminiClient is responsible only for executing raw HTTP requests to the Gemini REST API.
 * Following the Single Responsibility Principle, it does not build prompts or parse responses.
 */
public class GeminiClient {
    private final HttpClient httpClient;

    public GeminiClient() {
        // Initialize the HttpClient with a connection timeout
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Sends a POST request containing the prompt to the Gemini API.
     * 
     * @param prompt The instructions and user input to send to the Gemini model.
     * @return The raw JSON response string from the API.
     * @throws Exception If an I/O error occurs, the request times out, or the server returns a non-200 status code.
     */
    public String postGenerateContent(String prompt) throws Exception {

        String apiKey = AppConfig.GEMINI_API_KEY;

        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_GEMINI_API_KEY")) {
            throw new IllegalStateException("Gemini API key is not configured. Please update config/AppConfig.java");
        }

        // Standard endpoint for Gemini 2.5 Flash content generation
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

        // Escape JSON special characters in the prompt
        String escapedPrompt = prompt
                .replace("\\", "\\\\") // Escape backslashes
                .replace("\"", "\\\"") // Escape double quotes
                .replace("\n", "\\n")  // Escape newlines
                .replace("\r", "\\r");  // Escape carriage returns

        // Create the JSON payload
        String requestBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + escapedPrompt + "\"}]}]}";

        // Construct the POST request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(15)) // Set request timeout
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        // Send the HTTP request and receive the response as a String
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Validate the HTTP response code
        if (response.statusCode() != 200) {
            throw new RuntimeException("API response status code: " + response.statusCode() + ", body: " + response.body());
        }

        return response.body();
    }
}
