package service;

import client.GeminiClient;

/**
 * Service responsible for managing the AI recommendation logic.
 * It builds the prompt, invokes GeminiClient, parses the JSON response,
 * and formats the result.
 */
public class AIRecommendationService {
    private final GeminiClient geminiClient;

    public AIRecommendationService() {
        this.geminiClient = new GeminiClient();
    }

   
    //  Fetches book recommendations from Gemini API based on user's topic of interest.
      
  
    public String getRecommendations(String topic) throws Exception {
        // Build a precise prompt requesting 5 recommendations in a specific format
        String prompt = "You are a helpful librarian. Recommend exactly 5 books related to the topic: \"" + topic + "\".\n" +
                "For each book recommendation, provide the book name and a one-line reason why it is recommended.\n" +
                "Do not include any conversational filler, markdown formatting (like asterisks or bold tags), or introductory text.\n" +
                "Output exactly in the following format:\n\n" +
                "Recommended Books\n\n" +
                "1. [Book Name]\n" +
                "   Reason: [One-line reason why it is recommended]\n\n" +
                "2. [Book Name]\n" +
                "   Reason: [One-line reason why it is recommended]\n\n" +
                "3. [Book Name]\n" +
                "   Reason: [One-line reason why it is recommended]\n\n" +
                "4. [Book Name]\n" +
                "   Reason: [One-line reason why it is recommended]\n\n" +
                "5. [Book Name]\n" +
                "   Reason: [One-line reason why it is recommended]";

        // Call GeminiClient to get the raw JSON response
        String jsonResponse = geminiClient.postGenerateContent(prompt);

        // Parse the text content out of the JSON response
        String result = extractTextFromJson(jsonResponse);
        if (result == null || result.trim().isEmpty()) {
            throw new RuntimeException("Could not extract recommendation text from Gemini response.");
        }

        return result;
    }

    /**
     * Extracts the generated text from the Gemini JSON response without using external libraries.
     * Since this is a standard Java SE console application, this method uses custom string parsing
     * to keep the project light and dependency-free.
     * 
     */
    
    private String extractTextFromJson(String json) {
        // Look for the "text" key inside the JSON response
        int textIndex = json.indexOf("\"text\":");
        if (textIndex == -1) {
            textIndex = json.indexOf("\"text\" :");
        }
        if (textIndex == -1) {
            return null;
        }

        // Find the start of the string value (after the opening quote)
        int quoteStart = json.indexOf("\"", textIndex + 7);
        if (quoteStart == -1) {
            return null;
        }
        int start = quoteStart + 1;

        // Extract characters and handle escaped characters (e.g. \n, \", \\)
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\') {
                if (i + 1 < json.length()) {
                    char next = json.charAt(i + 1);
                    if (next == 'n') {
                        sb.append('\n');
                    } else if (next == 't') {
                        sb.append('\t');
                    } else if (next == '"') {
                        sb.append('"');
                    } else if (next == '\\') {
                        sb.append('\\');
                    } else {
                        sb.append(next);
                    }
                    i++;
                }
            } else if (c == '"') {
                // Found the end of the JSON string value
                break;
            } else {
                sb.append(c);
            }
        }

        return sb.toString();
    }
}
