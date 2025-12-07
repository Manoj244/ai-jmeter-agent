package com.ai.jmeteragent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * AI Configuration Dialog - Secure configuration management
 * Provides UI for API keys, endpoints, and privacy settings
 */
public class AiConfigDialog extends JDialog {
    
    private AiService aiService;
    private JPasswordField openaiApiKeyField;
    private JTextField localLlmEndpointField;
    private JCheckBox useLocalLlmCheckbox;
    private JSpinner maxRetriesSpinner;
    private JSpinner timeoutSpinner;
    private JButton testConnectivityButton;
    private JLabel statusLabel;
    private JComboBox<String> modelSelector;
    
    public AiConfigDialog(AiService aiService) {
        this.aiService = aiService;
        initializeDialog();
        setupComponents();
        setupLayout();
        setupEventHandlers();
        loadCurrentConfiguration();
    }
    
    private void initializeDialog() {
        setTitle("AI JMeter Agent - Configuration");
        setModal(true);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }
    
    private void setupComponents() {
        // OpenAI API Key
        openaiApiKeyField = new JPasswordField(40); // Use JPasswordField for security
        
        // Local LLM Endpoint
        localLlmEndpointField = new JTextField(40);
        localLlmEndpointField.setText("http://localhost:11434/api/generate");
        
        // Privacy mode toggle
        useLocalLlmCheckbox = new JCheckBox("Use Local LLM (Privacy Mode)");
        useLocalLlmCheckbox.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        
        // Model selector
        String[] models = {"gpt-4o", "gpt-4o-mini", "gpt-4", "gpt-3.5-turbo"};
        modelSelector = new JComboBox<>(models);
        modelSelector.setSelectedItem(aiService.getSelectedModel());
        
        // Retry configuration
        maxRetriesSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        timeoutSpinner = new JSpinner(new SpinnerNumberModel(30000, 5000, 120000, 5000));
        
        // Test connectivity button
        testConnectivityButton = new JButton("🔍 Test Connectivity");
        testConnectivityButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        
        // Status label
        statusLabel = new JLabel("Ready to configure");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        // Set border on the main panel instead
        
        // Main content panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Title
        JLabel titleLabel = new JLabel("🔧 AI JMeter Agent Configuration");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        // Separator
        gbc.gridy = 1; gbc.gridwidth = 2;
        mainPanel.add(new JSeparator(), gbc);
        
        // OpenAI Configuration Section
        gbc.gridwidth = 1; gbc.gridy = 2;
        JLabel openaiLabel = new JLabel("OpenAI API Key:");
        openaiLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        mainPanel.add(openaiLabel, gbc);
        
        gbc.gridx = 1;
        mainPanel.add(openaiApiKeyField, gbc);
        
        // Local LLM Configuration Section
        // Model Selection
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel modelLabel = new JLabel("OpenAI Model:");
        modelLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        mainPanel.add(modelLabel, gbc);
        
        gbc.gridx = 1;
        mainPanel.add(modelSelector, gbc);
        
        // Local LLM Endpoint
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel localLlmLabel = new JLabel("Local LLM Endpoint:");
        localLlmLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        mainPanel.add(localLlmLabel, gbc);
        
        gbc.gridx = 1;
        mainPanel.add(localLlmEndpointField, gbc);
        
        // Privacy Mode Toggle
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        mainPanel.add(useLocalLlmCheckbox, gbc);
        
        // Advanced Configuration Section
        gbc.gridy = 5; gbc.gridwidth = 2;
        JLabel advancedLabel = new JLabel("Advanced Configuration:");
        advancedLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        mainPanel.add(advancedLabel, gbc);
        
        // Max Retries
        gbc.gridwidth = 1; gbc.gridy = 6;
        JLabel retriesLabel = new JLabel("Max Retries:");
        mainPanel.add(retriesLabel, gbc);
        
        gbc.gridx = 1;
        mainPanel.add(maxRetriesSpinner, gbc);
        
        // Timeout
        gbc.gridx = 0; gbc.gridy = 7;
        JLabel timeoutLabel = new JLabel("Timeout (ms):");
        mainPanel.add(timeoutLabel, gbc);
        
        gbc.gridx = 1;
        mainPanel.add(timeoutSpinner, gbc);
        
        // Test Connectivity Button
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        mainPanel.add(testConnectivityButton, gbc);
        
        // Status Label
        gbc.gridy = 9;
        mainPanel.add(statusLabel, gbc);
        
        // Help Text
        gbc.gridy = 10;
        JTextArea helpText = new JTextArea(4, 50);
        helpText.setText("💡 Configuration Help:\n" +
                        "• OpenAI API Key: Get from https://platform.openai.com/api-keys\n" +
                        "• Local LLM: Use Ollama or similar local LLM service\n" +
                        "• Privacy Mode: Keeps data on your machine\n" +
                        "• Test Connectivity: Verify your configuration works");
        helpText.setEditable(false);
        helpText.setBackground(getBackground());
        helpText.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        mainPanel.add(helpText, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton saveButton = new JButton("💾 Save Configuration");
        saveButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveConfiguration();
            }
        });
        
        JButton cancelButton = new JButton("❌ Cancel");
        cancelButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        // Test connectivity button
        testConnectivityButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                testConnectivity();
            }
        });
        
        // Privacy mode toggle
        useLocalLlmCheckbox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updatePrivacyMode();
            }
        });
        
        // Window close handler
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadCurrentConfiguration() {
        // Load current configuration from AI service
        openaiApiKeyField.setText(aiService.getOpenaiApiKey() != null ? aiService.getOpenaiApiKey() : "");
        localLlmEndpointField.setText(aiService.getLocalLlmEndpoint());
        useLocalLlmCheckbox.setSelected(aiService.isUseLocalLlm());
        maxRetriesSpinner.setValue(aiService.getMaxRetries());
        timeoutSpinner.setValue(aiService.getTimeoutMs());
        
        updatePrivacyMode();
    }
    
    private void saveConfiguration() {
        try {
            // Update AI service configuration
            aiService.setOpenaiApiKey(new String(openaiApiKeyField.getPassword()).trim());
            aiService.setLocalLlmEndpoint(localLlmEndpointField.getText().trim());
            aiService.setUseLocalLlm(useLocalLlmCheckbox.isSelected());
            aiService.setMaxRetries((Integer) maxRetriesSpinner.getValue());
            aiService.setTimeoutMs((Integer) timeoutSpinner.getValue());
            aiService.setSelectedModel((String) modelSelector.getSelectedItem());
            
            // Save to file
            aiService.saveConfiguration();
            
            statusLabel.setText("✅ Configuration saved successfully");
            statusLabel.setForeground(Color.GREEN);
            
            // Show success message
            JOptionPane.showMessageDialog(this, 
                "Configuration saved successfully!\n\n" +
                "Your AI JMeter Agent is now configured and ready to use.", 
                "Configuration Saved", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Close dialog and initialize AI Assistant panel
            dispose();
            
            // Initialize and show AI Assistant panel
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    try {
                        System.out.println("[ai-jmeter-agent] Initializing AI Assistant panel after configuration save");
                        AiJMeterPlugin.getInstance().initializeAiAssistantPanel();
                    } catch (Exception e) {
                        System.err.println("[ai-jmeter-agent] Error initializing AI Assistant panel: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            });
            
        } catch (Exception e) {
            statusLabel.setText("❌ Error saving configuration: " + e.getMessage());
            statusLabel.setForeground(Color.RED);
            
            JOptionPane.showMessageDialog(this, 
                "Error saving configuration: " + e.getMessage(), 
                "Configuration Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void testConnectivity() {
        // Disable UI controls while testing
        testConnectivityButton.setEnabled(false);
        testConnectivityButton.setText("🔄 Testing...");
        statusLabel.setText("Testing connectivity...");

        // Run test off the EDT
        new Thread(() -> {
            String originalApiKey = aiService.getOpenaiApiKey();
            String originalEndpoint = aiService.getLocalLlmEndpoint();
            boolean originalUseLocal = aiService.isUseLocalLlm();

            try {
                // Temporarily apply values from the UI for the test
                aiService.setOpenaiApiKey(new String(openaiApiKeyField.getPassword()).trim());
                aiService.setLocalLlmEndpoint(localLlmEndpointField.getText().trim());
                aiService.setUseLocalLlm(useLocalLlmCheckbox.isSelected());

                String result = aiService.testConnectivity(useLocalLlmCheckbox.isSelected());

                // Log the detailed result so it's available in jmeter.log
                System.out.println("[ai-jmeter-agent] Connectivity test result: " + result);

                SwingUtilities.invokeLater(() -> {
                    if (result != null && result.toLowerCase().contains("rate limited")) {
                        statusLabel.setText(result);
                        statusLabel.setForeground(Color.RED);
                    } else if (result != null && result.contains("✅")) {
                        statusLabel.setText(result);
                        statusLabel.setForeground(Color.GREEN);
                    } else if (result != null && result.startsWith("❌")) {
                        statusLabel.setText(result);
                        statusLabel.setForeground(Color.RED);
                    } else {
                        statusLabel.setText(result != null ? result : "Unknown response from connectivity test");
                        statusLabel.setForeground(Color.BLACK);
                    }
                });

            } catch (Exception e) {
                String emsg = e.getMessage() != null ? e.getMessage() : e.toString();
                System.out.println("[ai-jmeter-agent] Connectivity test failed with exception: " + emsg);
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("❌ Connectivity test failed: " + emsg);
                    statusLabel.setForeground(Color.RED);
                });
            } finally {
                // Restore original configuration
                aiService.setOpenaiApiKey(originalApiKey);
                aiService.setLocalLlmEndpoint(originalEndpoint);
                aiService.setUseLocalLlm(originalUseLocal);

                SwingUtilities.invokeLater(() -> {
                    testConnectivityButton.setEnabled(true);
                    testConnectivityButton.setText("🔍 Test Connectivity");
                });
            }
        }).start();
    }

    private void updatePrivacyMode() {
        boolean useLocal = useLocalLlmCheckbox.isSelected();
        localLlmEndpointField.setEnabled(useLocal);
        if (useLocal) {
            statusLabel.setText("🔒 Privacy mode enabled - Using Local LLM");
            statusLabel.setForeground(Color.BLACK);
        } else {
            statusLabel.setText("☁️ Cloud mode enabled - Using OpenAI API");
            statusLabel.setForeground(Color.BLACK);
        }
    }
    
    /**
     * Show the configuration dialog
     */
    public void showDialog() {
        setVisible(true);
    }
    
    /**
     * Hide the configuration dialog
     */
    public void hideDialog() {
        setVisible(false);
    }
}
