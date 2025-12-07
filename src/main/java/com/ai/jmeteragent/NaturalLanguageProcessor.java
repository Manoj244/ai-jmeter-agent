package com.ai.jmeteragent;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Processes natural language commands for the AI JMeter Agent
 * Interprets user text input and maps it to appropriate actions
 */
public class NaturalLanguageProcessor {
    
    private TestPlanAnalyzer analyzer;
    
    // Command keywords for different actions
    private static final Set<String> ANALYZE_KEYWORDS = new HashSet<>(Arrays.asList(
        "analyze", "review", "check", "examine", "inspect", "look at", "evaluate", 
        "assess", "audit", "scan", "what do you see", "what's in"
    ));
    
    public NaturalLanguageProcessor(TestPlanAnalyzer analyzer) {
        this.analyzer = analyzer;
    }
    
    /**
     * Process a natural language command and return the appropriate response
     * @param command The user's natural language command
     * @return Response based on the command interpretation
     */
    public String processCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return "Please provide a command. Try asking me to analyze your test plan.";
        }
        
        String normalizedCommand = command.toLowerCase().trim();
        
        // Check if this is an analysis command
        if (isAnalysisCommand(normalizedCommand)) {
            try {
                String summary = analyzer.buildReadableSummary();
                String stats = analyzer.getTestPlanStatistics();
                String issues = analyzer.analyzeTestPlanIssues();
                StringBuilder sb = new StringBuilder();
                sb.append("Here is your test-plan analysis:\n\n");
                sb.append("Structure Summary:\n").append(summary).append("\n\n");
                sb.append("Statistics:\n").append(stats).append("\n\n");
                sb.append("Potential Issues & Anti-patterns:\n").append(issues);
                return sb.toString();
            } catch (Exception ex) {
                return "❌ Error performing analysis: " + ex.getMessage();
            }
        }
        
        // Default response if command not recognized
        return "I'm not sure what you're asking. Try commands like 'analyze my test plan' or 'review this script'.";
    }
    
    /**
     * Determine if the command is requesting test plan analysis
     */
    private boolean isAnalysisCommand(String command) {
        for (String keyword : ANALYZE_KEYWORDS) {
            if (command.contains(keyword)) {
                if (command.contains("test") || command.contains("plan") || 
                    command.contains("script") || command.contains("jmx") ||
                    command.contains("scenario")) {
                    return true;
                }
            }
        }
        return false;
    }
}