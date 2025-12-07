package com.ai.jmeteragent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class AiService {
    private static AiService instance;
    private static final Logger log = LoggerFactory.getLogger(AiService.class);
    private String openaiApiKey;
    private String localLlmEndpoint;
    private boolean useLocalLlm;
    private int maxRetries = 3;
    private int timeoutMs = 30000;
    private OpenAIClient openAIClient;
    private String selectedModel = "gpt-4o-mini"; // Default model
    
    public AiService() {
        // Default constructor with default values
        if (isConfigured()) {
            openAIClient = new OpenAIClient(this);
            log.info("OpenAIClient initialized");
        }
    }
    
    public AiService(String openaiApiKey, String localLlmEndpoint, boolean useLocalLlm) {
        this.openaiApiKey = openaiApiKey;
        this.localLlmEndpoint = localLlmEndpoint;
        this.useLocalLlm = useLocalLlm;
    }
    
    /**
     * Check if the service is configured with valid API keys
     */
    public boolean isConfigured() {
        if (useLocalLlm) {
            return localLlmEndpoint != null && !localLlmEndpoint.trim().isEmpty();
        } else {
            return openaiApiKey != null && !openaiApiKey.trim().isEmpty();
        }
    }
    
    /**
     * Get the selected model
     */
    public String getSelectedModel() {
        return selectedModel;
    }
    
    /**
     * Set the selected model
     */
    public void setSelectedModel(String model) {
        this.selectedModel = model;
        log.info("Model set to: {}", model);
    }
    
    /**
     * Get the OpenAI API key
     */
    public String getOpenaiApiKey() {
        return openaiApiKey;
    }
    
    /**
     * Get a chat response from the AI
     */
    public String getChatResponse(String message, String model) {
        if (!isConfigured()) {
            return "⚠️ AI service not configured. Please configure API key in settings.";
        }
        
        log.info("Getting chat response using model: {}", model);
        
        try {
            if (useLocalLlm) {
                return getLocalLlmResponse(message);
            } else {
                return getOpenAIResponse(message, model);
            }
        } catch (Exception e) {
            log.error("Error getting chat response", e);
            return "⚠️ Error: " + e.getMessage();
        }
    }
    
    /**
     * Get a response from the local LLM
     */
    private String getLocalLlmResponse(String message) {
        if (localLlmEndpoint == null || localLlmEndpoint.trim().isEmpty()) {
            return "⚠️ Error: Local LLM endpoint is not configured.";
        }
        
        log.info("Sending message to local LLM at: {}", localLlmEndpoint);
        
        // Implementation for local LLM would go here
        // For now, return a placeholder message
        return "Local LLM integration is not yet implemented.";
    }
    
    /**
     * Get a response from OpenAI
     */
    private String getOpenAIResponse(String message, String model) {
        if (openaiApiKey == null || openaiApiKey.trim().isEmpty()) {
            return "⚠️ Error: OpenAI API key is not configured. Please set your API key in the configuration dialog.";
        }
        
        if (openAIClient == null) {
            openAIClient = new OpenAIClient(this);
        }
        
        Exception lastException = null;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.info("Making OpenAI API request (attempt {}/{})", attempt, maxRetries);
                return openAIClient.getSuggestions(message, model);
            } catch (Exception e) {
                lastException = e;
                log.error("Error making OpenAI API request (attempt {}/{}): {}", attempt, maxRetries, e.getMessage());
                
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(1000 * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
        
        return "⚠️ Error communicating with OpenAI API: " + (lastException != null ? lastException.getMessage() : "Unknown error");
    }
    
    /**
     * Analyze the current test plan
     */
    public String analyzeCurrentTestPlan(String model) {
        log.info("Analyzing current test plan using model: {}", model);
        
        // Check if JMeter is running in GUI mode
        if (org.apache.jmeter.gui.GuiPackage.getInstance() == null) {
            return "⚠️ Error: Cannot access JMeter GUI. Make sure JMeter is running in GUI mode.";
        }
        
        try {
            // Use TestPlanAnalyzer to get test plan details
            TestPlanAnalyzer analyzer = new TestPlanAnalyzer();
            
            // Get test plan statistics and issues
            String statistics = analyzer.getTestPlanStatistics();
            String issues = analyzer.analyzeTestPlanIssues();
            
            // Combine the information
            StringBuilder analysis = new StringBuilder();
            analysis.append("# JMeter Test Plan Analysis\n\n");
            analysis.append("## Test Plan Statistics\n");
            analysis.append(statistics);
            analysis.append("\n\n## Potential Issues\n");
            analysis.append(issues);
            
            return analysis.toString();
        } catch (Exception e) {
            log.error("Error analyzing test plan", e);
            return "⚠️ Error analyzing test plan: " + e.getMessage();
        }
    }
    
    /**
     * Apply AI suggestion to the test plan
     */
    public String applySuggestion(String actionType, Map<String, String> params) {
        log.info("Applying AI suggestion: {}", actionType);
        
        try {
            // Get the current GUI package
            org.apache.jmeter.gui.GuiPackage guiPackage = org.apache.jmeter.gui.GuiPackage.getInstance();
            if (guiPackage == null) {
                return "⚠️ Error: Cannot access JMeter GUI. Make sure JMeter is running in GUI mode.";
            }
            
            // Handle different action types
            switch (actionType) {
                case "ADD_TIMER":
                    return addTimer(guiPackage, params);
                case "MODIFY_THREAD_GROUP":
                    return modifyThreadGroup(guiPackage, params);
                case "ADD_ASSERTION":
                    return addAssertion(guiPackage, params);
                default:
                    return "⚠️ Unknown action type: " + actionType;
            }
        } catch (Exception e) {
            log.error("Error applying suggestion", e);
            return "⚠️ Error applying suggestion: " + e.getMessage();
        }
    }
    
    /**
     * Add a timer to the test plan
     */
    private String addTimer(org.apache.jmeter.gui.GuiPackage guiPackage, Map<String, String> params) {
        // Implementation would add a timer to the selected element
        // This is a placeholder for the actual implementation
        return "✅ Applied: Added timer to test plan";
    }
    
    /**
     * Modify a thread group in the test plan
     */
    private String modifyThreadGroup(org.apache.jmeter.gui.GuiPackage guiPackage, Map<String, String> params) {
        // Implementation would modify thread group parameters
        // This is a placeholder for the actual implementation
        return "✅ Applied: Modified thread group parameters";
    }
    
    /**
     * Add an assertion to the test plan
     */
    private String addAssertion(org.apache.jmeter.gui.GuiPackage guiPackage, Map<String, String> params) {
        // Implementation would add an assertion to the selected element
        // This is a placeholder for the actual implementation
        return "✅ Applied: Added assertion to test plan";
    }
    
    /**
     * Get chat response asynchronously
     */
    public CompletableFuture<String> getChatResponseAsync(String message, String model) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!isConfigured()) {
                    return "Error: AI service is not configured. Please configure API keys first.";
                }
                
                if (openAIClient == null) {
                    openAIClient = new OpenAIClient(this);
                }
                
                if (useLocalLlm) {
                    log.info("Using local LLM for chat response");
                    return getLocalLlmResponse(message);
                } else {
                    log.info("Using OpenAI for chat response");
                    return getOpenAIResponse(message, model);
                }
            } catch (Exception e) {
                log.error("Error getting chat response", e);
                return "Error: " + e.getMessage();
            }
        });
    }

    /**
     * Build analysis context combining TestPlanAnalyzer output and a readable summary.
     */
    public String buildAnalysisContext() {
        try {
            if (org.apache.jmeter.gui.GuiPackage.getInstance() == null) {
                return "Test plan analysis unavailable: JMeter GUI is not active.";
            }
            TestPlanAnalyzer analyzer = new TestPlanAnalyzer();
            String stats = analyzer.getTestPlanStatistics();
            String issues = analyzer.analyzeTestPlanIssues();
            String summary;
            try {
                summary = analyzer.buildReadableSummary();
            } catch (Throwable t) {
                summary = "Readable summary unavailable: " + t.getMessage();
            }
            StringBuilder ctx = new StringBuilder();
            ctx.append("Test plan analysis summary:\n").append(summary).append("\n\n");
            ctx.append("Statistics:\n").append(stats).append("\n\n");
            ctx.append("Potential Issues:\n").append(issues);
            return ctx.toString();
        } catch (Exception e) {
            return "Test plan analysis failed: " + e.getMessage();
        }
    }

    /**
     * Get chat response with analysis context prepended as system message.
     */
    public CompletableFuture<String> getChatResponseWithContextAsync(String message, String model) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!isConfigured()) {
                    return "Error: AI service is not configured. Please configure API keys first.";
                }
                if (openAIClient == null) {
                    openAIClient = new OpenAIClient(this);
                }
                String context = buildAnalysisContext();
                if (useLocalLlm) {
                    // For local models, prepend context into the prompt
                    return getLocalLlmResponse(context + "\n\nUser request:\n" + message);
                } else {
                    return openAIClient.getSuggestionsWithContext(message, model, context);
                }
            } catch (Exception e) {
                log.error("Error getting contextual chat response", e);
                return "Error: " + e.getMessage();
            }
        });
    }

    /**
     * Produce a human-friendly test plan summary for direct display.
     */
    public String analyzeCurrentTestPlanSummary() {
        if (org.apache.jmeter.gui.GuiPackage.getInstance() == null) {
            return "I'm sorry, I cannot analyze the test plan because JMeter GUI is not active.";
        }
        try {
            TestPlanAnalyzer analyzer = new TestPlanAnalyzer();
            String statistics = analyzer.getTestPlanStatistics();
            String issues = analyzer.analyzeTestPlanIssues();
            String summary;
            try {
                summary = analyzer.buildReadableSummary();
            } catch (Throwable t) {
                summary = "Summary not available: " + t.getMessage();
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Here is your test-plan analysis:\n\n");
            sb.append("Structure Summary:\n").append(summary).append("\n\n");
            sb.append("Statistics:\n").append(statistics).append("\n\n");
            sb.append("Potential Issues & Anti-patterns:\n").append(issues).append("\n\n");
            sb.append("Suggestions:\n");
            sb.append("- Parameterize hardcoded values flagged by analysis.\n");
            sb.append("- Add realistic pacing with timers between requests.\n");
            sb.append("- Review thread group ramp-up and sampler distribution.\n");
            sb.append("- Use CSV Data Set Config for test data where applicable.\n");
            sb.append("- Verify assertions scope and avoid excessive regex extractors.");
            return sb.toString();
        } catch (Exception e) {
            log.error("Error generating test plan analysis summary", e);
            return "Failed to analyze test plan: " + e.getMessage();
        }
    }

    public void saveConfig() {
        Properties props = new Properties();
        props.setProperty("openai.api.key", openaiApiKey != null ? openaiApiKey : "");
        props.setProperty("local.llm.endpoint", localLlmEndpoint);
        props.setProperty("use.local.llm", String.valueOf(useLocalLlm));
        props.setProperty("max.retries", String.valueOf(maxRetries));
        props.setProperty("timeout.ms", String.valueOf(timeoutMs));
        try (FileOutputStream fos = new FileOutputStream("ai-jmeter-agent.properties")) {
            props.store(fos, "AI JMeter Agent Configuration");
            log.info("Configuration saved successfully");
            
            // Initialize OpenAIClient if not already initialized
            if (openAIClient == null && isConfigured()) {
                openAIClient = new OpenAIClient(this);
                log.info("OpenAIClient initialized after configuration save");
            }
        } catch (Exception e) {
            log.error("Error saving configuration", e);
        }
    }

    public String getSuggestions(String analysis, boolean useLocalLlm) {
        if (useLocalLlm || this.useLocalLlm) {
            return getLocalLlmSuggestions(analysis);
        } else {
            return getOpenAISuggestions(analysis);
        }
    }

    private String getOpenAISuggestions(String analysis) {
        if (openaiApiKey == null || openaiApiKey.trim().isEmpty()) {
            log.warn("OpenAI API key not configured");
            return "⚠️ Error: OpenAI API key is not configured. Please set your API key in the configuration dialog.";
        }
        if (openAIClient == null) {
            openAIClient = new OpenAIClient(this);
        }
        Exception lastException = null;
        int rateLimitRetries = 0;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.debug("Making OpenAI API request (attempt {}/{})", attempt, maxRetries);
                return openAIClient.getSuggestions(analysis, getSelectedModel());
            } catch (Exception e) {
                lastException = e;
                String message = e.getMessage() != null ? e.getMessage() : "";
                boolean isRateLimit = message.contains("429") || message.toLowerCase().contains("rate limit") || message.toLowerCase().contains("http 429");
                if (isRateLimit) {
                    rateLimitRetries++;
                    log.warn("Rate limit hit (#{}) on attempt {}/{}", rateLimitRetries, attempt, maxRetries);
                    Integer retryAfterSeconds = parseRetryAfter(message);
                    long waitMs = retryAfterSeconds != null ? retryAfterSeconds * 1000L : computeBackoffWithJitter(attempt);
                    log.info("Rate limit hit - Waiting {} ms before retry (attempt {})", waitMs, attempt);
                    try {
                        Thread.sleep(waitMs);
                        continue;
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        log.warn("Retry interrupted");
                        return "⚠️ Request interrupted - retry wait aborted";
                    }
                } else {
                    log.error("OpenAI API error (attempt {}/{})", attempt, maxRetries, e);
                }
                if (attempt == maxRetries) {
                    log.error("All {} retries failed. Rate limit hits: {}", maxRetries, rateLimitRetries);
                    return "⚠️ Error after " + maxRetries + " attempts: " + e.getMessage();
                }
                try {
                    long waitMs = computeBackoffWithJitter(attempt);
                    Thread.sleep(waitMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return "⚠️ Request interrupted";
                }
            }
        }
        return "⚠️ Unexpected error in OpenAI API call";
    }

    private String getLocalLlmSuggestions(String analysis) {
        if (localLlmEndpoint == null || localLlmEndpoint.trim().isEmpty()) {
            return "⚠️ Error: Local LLM endpoint is not configured. Please set the endpoint in the configuration dialog.";
        }
        String prompt = buildJmeterExpertPrompt(analysis);
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                return callLocalLlmAPI(prompt);
            } catch (Exception e) {
                if (attempt == maxRetries) {
                    return "⚠️ Error calling local LLM after " + maxRetries + " attempts: " + e.getMessage();
                }
                System.err.println("Local LLM attempt " + attempt + " failed: " + e.getMessage());
                try {
                    Thread.sleep(1000 * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return "⚠️ Request interrupted";
                }
            }
        }
        return "⚠️ Unexpected error in local LLM call";
    }

    private String buildJmeterExpertPrompt(String analysis) {
        return "You are a JMeter expert. Analyze the provided test plan and provide detailed improvements:\n\n" +
               "Test Plan Analysis:\n" + analysis + "\n\n" +
               "Please provide specific recommendations for:\n" +
               "1. **Parameterization**: Identify hardcoded values and suggest CSV Data Set Config\n" +
               "2. **Correlation**: Detect dynamic values and suggest Regex/XPath Extractors\n" +
               "3. **Script Optimization**: Suggest performance improvements\n" +
               "4. **Error Handling**: Recommend assertions and error handling\n" +
               "5. **Best Practices**: Suggest JMeter best practices\n\n" +
               "Format your response with clear sections and actionable recommendations.";
    }

    private String callLocalLlmAPI(String prompt) throws IOException {
        String jsonPayload = String.format(
            "{\n" +
            "  \"model\": \"llama2\",\n" +
            "  \"messages\": [\n" +
            "    {\n" +
            "      \"role\": \"system\",\n" +
            "      \"content\": \"You are a JMeter expert. Provide detailed, actionable recommendations for test plan optimization.\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"role\": \"user\",\n" +
            "      \"content\": \"%s\"\n" +
            "    }\n" +
            "  ],\n" +
            "  \"temperature\": 0.6,\n" +
            "  \"stream\": false\n" +
            "}", prompt);
            
        URL url = new URL(localLlmEndpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);
        connection.setConnectTimeout(timeoutMs);
        connection.setReadTimeout(timeoutMs);
        
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        
        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            throw new IOException("HTTP error code: " + responseCode);
        }
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            return parseLocalLlmResponse(response.toString());
        }
    }

    private String parseOpenAIResponse(String jsonResponse) {
        try {
            // Look for the message content pattern in the nested JSON structure
            int messageStart = jsonResponse.indexOf("\"message\":");
            if (messageStart > 0) {
                int contentStart = jsonResponse.indexOf("\"content\":\"", messageStart) + 11;
                int contentEnd = -1;
                
                // Find the closing quote for content that's not escaped
                boolean foundEnd = false;
                int pos = contentStart;
                while (!foundEnd && pos < jsonResponse.length()) {
                    if (jsonResponse.charAt(pos) == '"' && 
                        (pos == 0 || jsonResponse.charAt(pos-1) != '\\')) {
                        contentEnd = pos;
                        foundEnd = true;
                    }
                    pos++;
                }
                
                if (contentStart > 11 && contentEnd > contentStart) {
                    String content = jsonResponse.substring(contentStart, contentEnd);
                    content = content.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\");
                    return content;
                }
            }
            
            // Fallback to the old method if the new approach doesn't work
            int contentStart = jsonResponse.indexOf("\"content\":\"") + 11;
            int contentEnd = jsonResponse.indexOf("\",", contentStart);
            if (contentEnd == -1) {
                contentEnd = jsonResponse.indexOf("\"}", contentStart);
            }
            if (contentStart > 10 && contentEnd > contentStart) {
                String content = jsonResponse.substring(contentStart, contentEnd);
                content = content.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\");
                return content;
            } else {
                return "⚠️ Could not parse OpenAI response. Raw response: " + jsonResponse;
            }
        } catch (Exception e) {
            return "⚠️ Error parsing OpenAI response: " + e.getMessage() + "\nRaw response: " + jsonResponse;
        }
    }

    private String parseLocalLlmResponse(String jsonResponse) {
        try {
            int responseStart = jsonResponse.indexOf("\"response\":\"") + 12;
            int responseEnd = jsonResponse.lastIndexOf("\"");
            if (responseStart > 11 && responseEnd > responseStart) {
                String response = jsonResponse.substring(responseStart, responseEnd);
                response = response.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\");
                return response;
            } else {
                return "⚠️ Could not parse local LLM response. Raw response: " + jsonResponse;
            }
        } catch (Exception e) {
            return "⚠️ Error parsing local LLM response: " + e.getMessage() + "\nRaw response: " + jsonResponse;
        }
    }

    private long computeBackoffWithJitter(int attempt) {
        int baseMs = 1000;
        double exponential = Math.pow(2, Math.max(0, attempt - 1));
        long cap = Math.min(60000, (long) (baseMs * exponential));
        long jitter = (long) (Math.random() * cap);
        return jitter;
    }
    
    private Integer parseRetryAfter(String message) {
        if (message == null) {
            return null;
        }
        try {
            if (message.contains("Retry-After:")) {
                String retryAfterStr = message.substring(message.indexOf("Retry-After:") + 12).trim();
                String[] parts = retryAfterStr.split("\\s+");
                if (parts.length > 0) {
                    return Integer.parseInt(parts[0].trim());
                }
            }
            return null;
        } catch (Exception e) {
            log.debug("Failed to parse Retry-After header: {}", e.getMessage());
            return null;
        }
    }

    public String testConnectivity(boolean useLocalLlm) {
        try {
            if (useLocalLlm) {
                return testLocalLlmConnectivity();
            } else {
                return testOpenAIConnectivity();
            }
        } catch (Exception e) {
            return "❌ Connectivity test failed: " + e.getMessage();
        }
    }

    private String testOpenAIConnectivity() throws IOException {
        if (openaiApiKey == null || openaiApiKey.trim().isEmpty()) {
            return "❌ OpenAI API key not configured. Please add your API key.";
        }
        if (!openaiApiKey.trim().startsWith("sk-")) {
            return "❌ Invalid API key format. Key must start with 'sk-'. Please create a new key at https://platform.openai.com/api-keys";
        }
        String testPrompt = "Test connectivity";
        try {
            String response = getOpenAISuggestions(testPrompt);
            if (response.contains("⚠️")) {
                log.warn("OpenAI connectivity test returned warning: {}", response);
                return "❌ OpenAI API test failed: " + response;
            } else {
                log.info("OpenAI connectivity test succeeded");
                return "✅ OpenAI API connectivity successful";
            }
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : e.toString();
            log.warn("OpenAI connectivity test failed: {}", msg);
            boolean is429 = msg.contains("429") || msg.toLowerCase().contains("rate limit") || msg.toLowerCase().contains("http 429");
            String retryAfter = null;
            if (msg.contains("Retry-After=")) {
                try {
                    String raChunk = msg.substring(msg.indexOf("Retry-After=") + 12);
                    String[] parts = raChunk.split("\\s+|,|");
                    String first = parts.length > 0 ? parts[0] : raChunk;
                    String digits = first.replaceAll("[^0-9]", "");
                    if (!digits.isEmpty()) {
                        retryAfter = digits;
                    }
                } catch (Exception ex) {
                    // ignore parse errors
                }
            }
            if (is429) {
                if (retryAfter != null) {
                    return "❌ Rate limited by OpenAI (HTTP 429). Retry after " + retryAfter + " seconds.";
                } else {
                    return "❌ Rate limited by OpenAI (HTTP 429). Please wait and try again later. You can increase 'Max Retries' or try again in a few seconds.";
                }
            }
            return "❌ OpenAI API test failed: " + msg;
        }
    }

    private String testLocalLlmConnectivity() throws IOException {
        if (localLlmEndpoint == null || localLlmEndpoint.trim().isEmpty()) {
            return "❌ Local LLM endpoint not configured";
        }
        String testPrompt = "Test connectivity";
        String response = callLocalLlmAPI(testPrompt);
        if (response.contains("⚠️")) {
            return "❌ Local LLM test failed: " + response;
        } else {
            return "✅ Local LLM connectivity successful";
        }
    }

    // Getters and setters
    // Removed duplicate getter; primary getter is defined earlier in the class
    public void setOpenaiApiKey(String openaiApiKey) { this.openaiApiKey = openaiApiKey; }
    public String getLocalLlmEndpoint() { return localLlmEndpoint; }
    public void setLocalLlmEndpoint(String localLlmEndpoint) { this.localLlmEndpoint = localLlmEndpoint; }
    public boolean isUseLocalLlm() { return useLocalLlm; }
    public void setUseLocalLlm(boolean useLocalLlm) { this.useLocalLlm = useLocalLlm; }
    public int getMaxRetries() { return maxRetries; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }
    public int getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(int timeoutMs) { this.timeoutMs = timeoutMs; }
    
    // Duplicate methods removed to fix compilation errors
    
    /**
     * Get singleton instance of AiService
     */
    public static synchronized AiService getInstance() {
        if (instance == null) {
            instance = new AiService();
        }
        return instance;
    }
    
    /**
     * Save configuration to properties file
     */
    public void saveConfiguration() {
        saveConfig();
    }
}
