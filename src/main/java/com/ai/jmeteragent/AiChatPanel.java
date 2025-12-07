package com.ai.jmeteragent;

import org.apache.jmeter.gui.GuiPackage;
import org.apache.jmeter.testelement.TestPlan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AI Chat Panel - Persistent right-side panel for AI Assistant
 * Provides chat interface for interacting with AI and analyzing test plans
 */
public class AiChatPanel extends JPanel {
    private static final Logger log = LoggerFactory.getLogger(AiChatPanel.class);
    private static AiChatPanel instance;
    
    private AiService aiService;
    private JTextPane chatHistoryPane;
    private JTextArea messageInputArea;
    private JButton sendButton;
    private JButton analyzeTestPlanButton;
    private JButton applySuggestionButton;
    private JButton clearChatButton;
    private JLabel statusLabel;
    private JComboBox<String> modelSelector;
    private ExecutorService executorService;
    private List<AiMessage> messageHistory;
    private SimpleDateFormat timeFormat;
    
    // Available OpenAI models
    private static final String[] OPENAI_MODELS = {
        "gpt-4", "gpt-4o", "gpt-4o-mini", "gpt-3.5-turbo"
    };
    
    /**
     * Get singleton instance of the chat panel
     */
    public static synchronized AiChatPanel getInstance(AiService aiService) {
        if (instance == null) {
            instance = new AiChatPanel(aiService);
        } else {
            // Update the service if needed
            instance.aiService = aiService;
        }
        return instance;
    }
    
    private AiChatPanel(AiService aiService) {
        this.aiService = aiService;
        this.executorService = Executors.newSingleThreadExecutor();
        this.messageHistory = new ArrayList<>();
        this.timeFormat = new SimpleDateFormat("HH:mm:ss");
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        
        // Log initialization
        log.info("AI Chat Panel initialized");
    }
    
    private void initializeComponents() {
        // Chat history area with styled text
        chatHistoryPane = new JTextPane();
        chatHistoryPane.setEditable(false);
        chatHistoryPane.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        // Model selector
        modelSelector = new JComboBox<>(OPENAI_MODELS);
        if (aiService != null && aiService.getSelectedModel() != null) {
            modelSelector.setSelectedItem(aiService.getSelectedModel());
        }
        
        // Message input area
        messageInputArea = new JTextArea(3, 40);
        messageInputArea.setLineWrap(true);
        messageInputArea.setWrapStyleWord(true);
        messageInputArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        // Buttons
        sendButton = new JButton("Send");
        sendButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        
        analyzeTestPlanButton = new JButton("Analyze Test Plan");
        analyzeTestPlanButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        
        applySuggestionButton = new JButton("Apply Suggestion");
        applySuggestionButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        applySuggestionButton.setEnabled(false); // Disabled until a suggestion is available
        
        clearChatButton = new JButton("Clear Chat");
        clearChatButton.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        // Status label
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        
        // Add welcome message
        addMessage(new AiMessage("Welcome to the AI JMeter Agent! I can help you analyze and improve your test plans. Type a message or click 'Analyze Test Plan' to get started.", AiMessage.MessageType.AI));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Top panel with model selector
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Model:"));
        topPanel.add(modelSelector);
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel with chat history
        JScrollPane chatScrollPane = new JScrollPane(chatHistoryPane);
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        add(chatScrollPane, BorderLayout.CENTER);
        
        // Bottom panel with input area and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        // Input area
        JScrollPane inputScrollPane = new JScrollPane(messageInputArea);
        bottomPanel.add(inputScrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(sendButton);
        buttonPanel.add(analyzeTestPlanButton);
        buttonPanel.add(applySuggestionButton);
        buttonPanel.add(clearChatButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Status panel
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(statusLabel);
        bottomPanel.add(statusPanel, BorderLayout.NORTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        // Send button action
        sendButton.addActionListener(e -> sendMessage());
        
        // Enter key in message input area
        messageInputArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && e.isControlDown()) {
                    sendMessage();
                    e.consume();
                }
            }
        });
        
        // Analyze Test Plan button
        analyzeTestPlanButton.addActionListener(e -> analyzeTestPlan());
        
        // Apply Suggestion button
        applySuggestionButton.addActionListener(e -> applySuggestion());
        
        // Clear Chat button
        clearChatButton.addActionListener(e -> clearChat());
        
        // Model selector
        modelSelector.addActionListener(e -> {
            String selectedModel = (String) modelSelector.getSelectedItem();
            aiService.setSelectedModel(selectedModel);
            log.info("Model changed to: {}", selectedModel);
        });
    }
    
    /**
     * Send a message to the AI and display the response
     */
    private void sendMessage() {
        String message = messageInputArea.getText().trim();
        if (message.isEmpty()) {
            return;
        }
        
        // Add user message to chat
        AiMessage userMessage = new AiMessage(message, AiMessage.MessageType.USER);
        addMessage(userMessage);
        
        // Clear input area
        messageInputArea.setText("");
        
        // Delegate to unified processor to handle keywords and context
        processUserMessage(message);
    }
    
    /**
     * Analyze the current test plan and send it to the AI
     */
    private void analyzeTestPlan() {
        // Get current test plan
        TestPlan testPlan = null;
        try {
            // Use helper that leverages TestPlanAnalyzer to fetch current test plan
            testPlan = getCurrentTestPlan();
        } catch (Exception e) {
            log.error("Error getting test plan", e);
            addMessage(new AiMessage("⚠️ Error: Could not access test plan. Is JMeter running with a test plan open?", 
                AiMessage.MessageType.SYSTEM));
            return;
        }
        
        if (testPlan == null) {
            addMessage(new AiMessage("⚠️ No test plan is currently open. Please open a test plan first.", 
                AiMessage.MessageType.SYSTEM));
            return;
        }
        
        // Show analyzing message
        setStatus("Analyzing test plan...");
        addMessage(new AiMessage("Analyzing your test plan...", AiMessage.MessageType.SYSTEM));
        
        // Get selected model
        String selectedModel = (String) modelSelector.getSelectedItem();
        
        // Analyze test plan asynchronously
        CompletableFuture.supplyAsync(() -> {
            try {
                return aiService.analyzeCurrentTestPlan((String) modelSelector.getSelectedItem());
            } catch (Exception e) {
                log.error("Error analyzing test plan", e);
                return "⚠️ Error analyzing test plan: " + e.getMessage();
            }
        }, executorService).thenAccept(analysis -> {
            // Send analysis to AI
            CompletableFuture.supplyAsync(() -> {
                try {
                    String prompt = "Here is a JMeter test plan analysis. Please provide optimization suggestions:\n\n" + analysis;
                    return aiService.getChatResponse(prompt, (String) modelSelector.getSelectedItem());
                } catch (Exception e) {
                    log.error("Error getting AI suggestions for test plan", e);
                    return "⚠️ Error: " + e.getMessage();
                }
            }, executorService).thenAccept(response -> {
                // Update UI on EDT
                SwingUtilities.invokeLater(() -> {
                    // Add AI response
                    AiMessage aiMessage = new AiMessage(response, AiMessage.MessageType.AI);
                    addMessage(aiMessage);
                    
                    // Enable apply suggestion button
                    applySuggestionButton.setEnabled(true);
                    
                    // Reset status
                    setStatus("Ready");
                });
            });
        });
    }
    
    /**
     * Apply a suggestion to the test plan
     */
    private void applySuggestion() {
        // This would be implemented to parse the last AI suggestion and apply changes
        // For now, just show a message
        addMessage(new AiMessage("This feature is not yet implemented. In the future, it will allow you to apply AI suggestions directly to your test plan.", 
            AiMessage.MessageType.SYSTEM));
    }
    
    /**
     * Clear the chat history
     */
    private void clearChat() {
        messageHistory.clear();
        updateChatDisplay();
        addMessage(new AiMessage("Chat history cleared. How can I help you with your JMeter test plan?", 
            AiMessage.MessageType.AI));
    }
    
    /**
     * Add a message to the chat history
     */
    private void addMessage(AiMessage message) {
        messageHistory.add(message);
        updateChatDisplay();
        
        // Scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollPane scrollPane = (JScrollPane) chatHistoryPane.getParent().getParent();
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
    
    /**
     * Update the chat display with all messages
     */
    private void updateChatDisplay() {
        // Clear the document
        chatHistoryPane.setText("");
        StyledDocument doc = chatHistoryPane.getStyledDocument();
        
        // Define styles
        Style userStyle = chatHistoryPane.addStyle("UserStyle", null);
        StyleConstants.setForeground(userStyle, new Color(0, 100, 200));
        StyleConstants.setBold(userStyle, true);
        StyleConstants.setAlignment(userStyle, StyleConstants.ALIGN_RIGHT);
        
        Style aiStyle = chatHistoryPane.addStyle("AIStyle", null);
        StyleConstants.setForeground(aiStyle, new Color(60, 60, 60));
        StyleConstants.setBold(aiStyle, false);
        
        Style systemStyle = chatHistoryPane.addStyle("SystemStyle", null);
        StyleConstants.setForeground(systemStyle, new Color(150, 150, 150));
        StyleConstants.setItalic(systemStyle, true);
        
        Style timestampStyle = chatHistoryPane.addStyle("TimestampStyle", null);
        StyleConstants.setForeground(timestampStyle, Color.GRAY);
        StyleConstants.setFontSize(timestampStyle, 9);
        
        // Add each message
        for (AiMessage message : messageHistory) {
            try {
                // Add timestamp
                String timestamp = "[" + timeFormat.format(message.getTimestamp()) + "] ";
                doc.insertString(doc.getLength(), timestamp, timestampStyle);
                
                // Add sender
                String sender = message.isUserMessage() ? "You: " : 
                               message.isAiMessage() ? "AI: " : "System: ";
                Style style = message.isUserMessage() ? userStyle : 
                             message.isAiMessage() ? aiStyle : systemStyle;
                doc.insertString(doc.getLength(), sender, style);
                
                // Add message content
                doc.insertString(doc.getLength(), message.getContent() + "\n\n", style);
            } catch (BadLocationException e) {
                log.error("Error updating chat display", e);
            }
        }
    }
    
    /**
     * Set the status message
     */
    private void setStatus(String status) {
        statusLabel.setText(status);
    }
    
    private void processUserMessage(final String message) {
        // Update status
        updateStatus("Processing your message...");
        
        // Disable send button while processing
        sendButton.setEnabled(false);
        
        // Process in background thread
        executorService.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    // Check if API key is configured
                    if (aiService.getOpenaiApiKey() == null || aiService.getOpenaiApiKey().trim().isEmpty()) {
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                appendToChatHistory("AI Assistant", "⚠️ OpenAI API key is not configured. Please go to Tools > AI Configuration to set up your API key.");
                                updateStatus("Ready");
                                sendButton.setEnabled(true);
                            }
                        });
                        return;
                    }
                    
                    String lower = message.toLowerCase();
                    boolean wantsAnalysis = lower.contains("understand") || lower.contains("analyze") || lower.contains("analysis") ||
                                            lower.contains("explain") || lower.contains("explanation") || lower.contains("summarize") ||
                                            lower.contains("summary") || lower.contains("test plan") || lower.contains("script");

                    String model = (String) modelSelector.getSelectedItem();
                    String response;
                    if (wantsAnalysis) {
                        // If GUI not active, return the mandated message
                        if (GuiPackage.getInstance() == null) {
                            response = "I'm sorry, I cannot analyze the test plan because JMeter GUI is not active.";
                        } else {
                            // First, show the analysis summary to the user
                            String analysisSummary = aiService.analyzeCurrentTestPlanSummary();
                            SwingUtilities.invokeLater(new Runnable() {
                                @Override
                                public void run() {
                                    appendToChatHistory("AI Assistant", analysisSummary);
                                }
                            });
                            // Then, get an AI response with the analysis context prepended
                            response = aiService.getChatResponseWithContextAsync(message, model).get();
                        }
                    } else {
                        // Regular chat
                        response = aiService.getChatResponseAsync(message, model).get();
                    }
                    
                    // Update UI on EDT
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            if (response != null) {
                                appendToChatHistory("AI Assistant", response);
                            } else {
                                appendToChatHistory("AI Assistant", "Sorry, I encountered an error processing your request. Please check the JMeter log for details.");
                            }
                            updateStatus("Ready");
                            sendButton.setEnabled(true);
                        }
                    });
                } catch (Exception e) {
                    log.error("Error processing message", e);
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            appendToChatHistory("AI Assistant", "Error: " + e.getMessage());
                            updateStatus("Error occurred");
                            sendButton.setEnabled(true);
                        }
                    });
                }
            }
        });
    }
    
    private void analyzeCurrentTestPlan() {
        log.info("Starting test plan analysis");
        
        // Update status
        updateStatus("Analyzing test plan...");
        
        // Disable analyze button while processing
        analyzeTestPlanButton.setEnabled(false);
        
        // Process in background thread
        executorService.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    // Get current test plan
                    TestPlan testPlan = getCurrentTestPlan();
                    if (testPlan == null) {
                        log.warn("No test plan is currently open");
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                appendToChatHistory("AI Assistant", "No test plan found. Please open or create a test plan first.");
                                updateStatus("Ready");
                                analyzeTestPlanButton.setEnabled(true);
                            }
                        });
                        return;
                    }
                    
                    log.info("Test plan found: " + testPlan.getName());
                    
                    // Check if API key is configured
                    if (aiService.getOpenaiApiKey() == null || aiService.getOpenaiApiKey().trim().isEmpty()) {
                        log.warn("AI service is not configured for test plan analysis");
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                appendToChatHistory("AI Assistant", "⚠️ OpenAI API key is not configured. Please go to Tools > AI Configuration to set up your API key.");
                                updateStatus("Ready");
                                analyzeTestPlanButton.setEnabled(true);
                            }
                        });
                        return;
                    }
                    
                    // Extract test plan details
                    log.info("Extracting test plan details for analysis");
                    TestPlanAnalyzer analyzer = new TestPlanAnalyzer();
                    String testPlanDetails = analyzer.analyzeTestPlanIssues() + "\n" + analyzer.getTestPlanStatistics();
                    
                    // Add test plan details to chat
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            appendToChatHistory("You", "Please analyze my current test plan.");
                            appendToChatHistory("AI Assistant", "Analyzing your test plan...\n\n" + testPlanDetails);
                            
                            log.info("Sending test plan to AI service for analysis");
                            // Get AI suggestions
                            processUserMessage("Based on this test plan analysis, what improvements would you suggest? " + testPlanDetails);
                            
                            updateStatus("Ready");
                            analyzeTestPlanButton.setEnabled(true);
                        }
                    });
                } catch (Exception e) {
                    log.error("Error analyzing test plan", e);
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            appendToChatHistory("AI Assistant", "Error analyzing test plan: " + e.getMessage());
                            updateStatus("Error occurred");
                            analyzeTestPlanButton.setEnabled(true);
                        }
                    });
                }
            }
        });
    }
    
    private TestPlan getCurrentTestPlan() {
        try {
            GuiPackage guiPackage = GuiPackage.getInstance();
            if (guiPackage != null) {
                return new TestPlanAnalyzer().getCurrentTestPlan();
            }
        } catch (Exception e) {
            log.error("Error getting current test plan", e);
        }
        return null;
    }
    
    private void appendToChatHistory(String sender, String message) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        String timestamp = sdf.format(new Date());
        
        // Use chatHistoryPane instead of chatHistoryArea
        StyledDocument doc = chatHistoryPane.getStyledDocument();
        try {
            doc.insertString(doc.getLength(), "[" + timestamp + "] " + sender + ":\n", null);
            doc.insertString(doc.getLength(), message + "\n\n", null);
        } catch (Exception e) {
            log.error("Error appending to chat history", e);
        }
        
        // Scroll to bottom
        chatHistoryPane.setCaretPosition(doc.getLength());
    }
    
    private void updateStatus(String status) {
        statusLabel.setText(status);
    }
    
    /**
     * Clean up resources when panel is closed
     */
    public void cleanup() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}