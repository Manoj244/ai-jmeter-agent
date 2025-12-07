package com.ai.jmeteragent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import java.io.*;
import java.nio.charset.StandardCharsets;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class OpenAIClient {
    private static final Logger log = LoggerFactory.getLogger(OpenAIClient.class);
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    
    private AiService aiService;
    private ObjectMapper objectMapper;
    private String apiKey;
    
    public OpenAIClient(AiService aiService) {
        this.aiService = aiService;
        this.objectMapper = new ObjectMapper();
        this.apiKey = aiService.getOpenaiApiKey();
    }
    
    // Removed duplicate simple implementation; unified on the robust implementation below
    
    /**
     * Get response from local LLM
     */
    public String getLocalLlmResponse(String message) throws IOException {
        log.info("Sending message to local LLM at: " + aiService.getLocalLlmEndpoint());
        
        HttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(aiService.getLocalLlmEndpoint());
        
        // Set headers
        httpPost.setHeader("Content-Type", "application/json");
        
        // Create request body
        ObjectNode rootNode = objectMapper.createObjectNode();
        rootNode.put("model", "llama2");
        rootNode.put("prompt", "You are an AI assistant for JMeter performance testing. Help the user analyze and improve their test plans.\n\nUser: " + message);
        rootNode.put("stream", false);
        
        // Set request entity
        httpPost.setEntity(new StringEntity(rootNode.toString(), StandardCharsets.UTF_8));
        
        // Execute request
        HttpResponse response = httpClient.execute(httpPost);
        HttpEntity entity = response.getEntity();
        
        if (entity != null) {
            String responseString = EntityUtils.toString(entity);
            JsonNode jsonResponse = objectMapper.readTree(responseString);
            
            if (jsonResponse.has("response")) {
                return jsonResponse.get("response").asText();
            } else if (jsonResponse.has("error")) {
                return "Error: " + jsonResponse.get("error").asText();
            }
        }
        
        return "No response from local LLM";
    }
    private static final int RATE_LIMIT_STATUS = 429;
    private static final String RETRY_AFTER_HEADER = "Retry-After";
    private static final String RATE_LIMIT_LIMIT_HEADER = "x-ratelimit-limit";
    private static final String RATE_LIMIT_REMAINING_HEADER = "x-ratelimit-remaining";
    private static final String RATE_LIMIT_RESET_HEADER = "x-ratelimit-reset";
    
    private final HttpClient httpClient = HttpClients.createDefault();

    public String getSuggestions(String prompt, String model) throws Exception {
        log.info("Getting suggestions from OpenAI API using model: {}", model);
        
        if (apiKey == null || apiKey.isEmpty()) {
            throw new Exception("OpenAI API key not configured");
        }
        
        // Use default model if not specified
        if (model == null || model.isEmpty()) {
            model = aiService.getSelectedModel();
        }
        
        try {
            return getOpenAIResponse(prompt, model);
        } catch (Exception e) {
            log.error("Error getting suggestions from OpenAI", e);
            throw new Exception("Failed to get AI suggestions: " + e.getMessage());
        }
    }

    /**
     * Get suggestions while prepending a system context message with test plan analysis.
     */
    public String getSuggestionsWithContext(String userPrompt, String model, String context) throws Exception {
        log.info("Getting suggestions with analysis context using model: {}", model);

        if (apiKey == null || apiKey.isEmpty()) {
            throw new Exception("OpenAI API key not configured");
        }

        if (model == null || model.isEmpty()) {
            model = aiService.getSelectedModel();
        }

        try {
            return getOpenAIResponseWithContext(userPrompt, model, context);
        } catch (Exception e) {
            log.error("Error getting suggestions with context from OpenAI", e);
            throw new Exception("Failed to get AI suggestions: " + e.getMessage());
        }
    }
    
    public String getOpenAIResponse(String prompt, String model) throws Exception {
        if (model == null || model.isEmpty()) {
            model = aiService.getSelectedModel();
        }
        String requestBody = String.format(
            "{\n" +
            "  \"model\": \"%s\",\n" +
            "  \"messages\": [\n" +
            "    {\n" +
            "      \"role\": \"system\",\n" +
            "      \"content\": \"You are a helpful JMeter testing assistant. Provide concise, practical advice.\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"role\": \"user\",\n" +
            "      \"content\": \"%s\"\n" +
            "    }\n" +
            "  ],\n" +
            "  \"temperature\": 0.7,\n" +
            "  \"max_tokens\": 700\n" +
            "}",
            model, prompt.replace("\"", "\\\"").replace("\n", "\\n")
        );

        HttpPost request = new HttpPost(OPENAI_API_URL);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Authorization", "Bearer " + apiKey);
        request.setEntity(new StringEntity(requestBody, StandardCharsets.UTF_8));

        try {
            log.debug("Sending request to OpenAI API");
            HttpResponse response = httpClient.execute(request);
            int statusCode = response.getStatusLine().getStatusCode();
            
            // Get response body regardless of status code
            HttpEntity entity = response.getEntity();
            String responseBody = entity != null ? EntityUtils.toString(entity) : "";
            
            if (statusCode != 200) {
                // Build detailed error information
                StringBuilder details = new StringBuilder();
                details.append("\nOpenAI API Error Details:\n");
                details.append("Status Code: ").append(statusCode).append("\n");
                details.append("Response Body: ").append(responseBody).append("\n");
                details.append("Response Headers:\n");
                
                // Log rate limit headers if present
                String retryAfter = response.getFirstHeader(RETRY_AFTER_HEADER) != null ? 
                                  response.getFirstHeader(RETRY_AFTER_HEADER).getValue() : null;
                String rateLimit = response.getFirstHeader(RATE_LIMIT_LIMIT_HEADER) != null ? 
                                 response.getFirstHeader(RATE_LIMIT_LIMIT_HEADER).getValue() : null;
                String rateLimitRemaining = response.getFirstHeader(RATE_LIMIT_REMAINING_HEADER) != null ? 
                                         response.getFirstHeader(RATE_LIMIT_REMAINING_HEADER).getValue() : null;
                String rateLimitReset = response.getFirstHeader(RATE_LIMIT_RESET_HEADER) != null ? 
                                      response.getFirstHeader(RATE_LIMIT_RESET_HEADER).getValue() : null;

                if (retryAfter != null) {
                    details.append("  ").append(RETRY_AFTER_HEADER).append(": ").append(retryAfter).append("\n");
                }
                if (rateLimit != null) {
                    details.append("  ").append(RATE_LIMIT_LIMIT_HEADER).append(": ").append(rateLimit).append("\n");
                    details.append("  ").append(RATE_LIMIT_REMAINING_HEADER).append(": ").append(rateLimitRemaining).append("\n");
                    details.append("  ").append(RATE_LIMIT_RESET_HEADER).append(": ").append(rateLimitReset).append("\n");
                }
                
                // Log full details
                log.warn(details.toString());

                if (statusCode == RATE_LIMIT_STATUS) {
                    StringBuilder msg = new StringBuilder("Rate limit exceeded.");
                    if (retryAfter != null) {
                        msg.append(" Retry after ").append(retryAfter).append(" seconds.");
                    }
                    if (rateLimit != null) {
                        msg.append(" Rate limit: ").append(rateLimit)
                           .append(", Remaining: ").append(rateLimitRemaining)
                           .append(", Reset at: ").append(rateLimitReset);
                    }
                    msg.append(" Response: ").append(responseBody);
                    throw new IOException(msg.toString());
                } else {
                    throw new IOException("HTTP " + statusCode + ": " + responseBody);
                }
            }

            return parseOpenAIResponse(responseBody);
        } catch (IOException e) {
            log.error("Failed to call OpenAI API", e);
            throw e;
        }
    }

    /**
     * Call Chat Completions API adding a second system message with analysis context.
     */
    public String getOpenAIResponseWithContext(String userPrompt, String model, String context) throws Exception {
        if (model == null || model.isEmpty()) {
            model = aiService.getSelectedModel();
        }

        String safeUser = userPrompt == null ? "" : userPrompt.replace("\"", "\\\"").replace("\n", "\\n");
        String safeContext = context == null ? "" : context.replace("\"", "\\\"").replace("\n", "\\n");

        String requestBody = String.format(
            "{\n" +
            "  \"model\": \"%s\",\n" +
            "  \"messages\": [\n" +
            "    {\n" +
            "      \"role\": \"system\",\n" +
            "      \"content\": \"You are a helpful JMeter testing assistant. Provide concise, practical advice.\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"role\": \"system\",\n" +
            "      \"content\": \"%s\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"role\": \"user\",\n" +
            "      \"content\": \"%s\"\n" +
            "    }\n" +
            "  ],\n" +
            "  \"temperature\": 0.7,\n" +
            "  \"max_tokens\": 700\n" +
            "}",
            model, safeContext, safeUser
        );

        HttpPost request = new HttpPost(OPENAI_API_URL);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Authorization", "Bearer " + apiKey);
        request.setEntity(new StringEntity(requestBody, StandardCharsets.UTF_8));

        try {
            log.debug("Sending contextual request to OpenAI API");
            HttpResponse response = httpClient.execute(request);
            int statusCode = response.getStatusLine().getStatusCode();
            HttpEntity entity = response.getEntity();
            String responseBody = entity != null ? EntityUtils.toString(entity) : "";

            if (statusCode != 200) {
                StringBuilder details = new StringBuilder();
                details.append("\nOpenAI API Error Details:\n");
                details.append("Status Code: ").append(statusCode).append("\n");
                details.append("Response Body: ").append(responseBody).append("\n");

                String retryAfter = response.getFirstHeader(RETRY_AFTER_HEADER) != null ? 
                                  response.getFirstHeader(RETRY_AFTER_HEADER).getValue() : null;
                String rateLimit = response.getFirstHeader(RATE_LIMIT_LIMIT_HEADER) != null ? 
                                 response.getFirstHeader(RATE_LIMIT_LIMIT_HEADER).getValue() : null;
                String rateLimitRemaining = response.getFirstHeader(RATE_LIMIT_REMAINING_HEADER) != null ? 
                                         response.getFirstHeader(RATE_LIMIT_REMAINING_HEADER).getValue() : null;
                String rateLimitReset = response.getFirstHeader(RATE_LIMIT_RESET_HEADER) != null ? 
                                      response.getFirstHeader(RATE_LIMIT_RESET_HEADER).getValue() : null;

                if (retryAfter != null) {
                    details.append("  ").append(RETRY_AFTER_HEADER).append(": ").append(retryAfter).append("\n");
                }
                if (rateLimit != null) {
                    details.append("  ").append(RATE_LIMIT_LIMIT_HEADER).append(": ").append(rateLimit).append("\n");
                    details.append("  ").append(RATE_LIMIT_REMAINING_HEADER).append(": ").append(rateLimitRemaining).append("\n");
                    details.append("  ").append(RATE_LIMIT_RESET_HEADER).append(": ").append(rateLimitReset).append("\n");
                }
                log.warn(details.toString());

                if (statusCode == RATE_LIMIT_STATUS) {
                    StringBuilder msg = new StringBuilder("Rate limit exceeded.");
                    if (retryAfter != null) {
                        msg.append(" Retry after ").append(retryAfter).append(" seconds.");
                    }
                    if (rateLimit != null) {
                        msg.append(" Rate limit: ").append(rateLimit)
                           .append(", Remaining: ").append(rateLimitRemaining)
                           .append(", Reset at: ").append(rateLimitReset);
                    }
                    msg.append(" Response: ").append(responseBody);
                    throw new IOException(msg.toString());
                } else {
                    throw new IOException("HTTP " + statusCode + ": " + responseBody);
                }
            }

            return parseOpenAIResponse(responseBody);
        } catch (IOException e) {
            log.error("Failed to call OpenAI API with context", e);
            throw e;
        }
    }
    
    /**
     * Parse response for non-200 status codes to extract useful info
     */
    private String parseErrorResponse(HttpResponse response) throws IOException {
        // Get response body
        String responseBody = EntityUtils.toString(response.getEntity());
        
        // Build error details
        StringBuilder details = new StringBuilder()
            .append("\nOpenAI API Error Details:\n")
            .append("Status: ").append(response.getStatusLine()).append("\n")
            .append("Body: ").append(responseBody).append("\n")
            .append("Headers:\n");

        // Add rate limit headers if present
        String[] headers = {
            RETRY_AFTER_HEADER,
            RATE_LIMIT_LIMIT_HEADER,
            RATE_LIMIT_REMAINING_HEADER,
            RATE_LIMIT_RESET_HEADER
        };

        for (String header : headers) {
            if (response.getFirstHeader(header) != null) {
                details.append("  ")
                      .append(header)
                      .append(": ")
                      .append(response.getFirstHeader(header).getValue())
                      .append("\n");
            }
        }

        // Log full details for debugging
        log.warn(details.toString());

        return responseBody;
    }

    private static String parseOpenAIResponse(String jsonResponse) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonResponse);
            // New Chat Completions format: choices[0].message.content
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            if (!contentNode.isMissingNode() && !contentNode.isNull()) {
                return contentNode.asText();
            }
            // If the expected field is missing, report clearly with raw payload
            return "⚠️ Could not parse AI response. Raw response: " + jsonResponse;
        } catch (Exception e) {
            return "⚠️ Error parsing AI response: " + e.getMessage() + "\nRaw response: " + jsonResponse;
        }
    }
}
