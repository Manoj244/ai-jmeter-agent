package com.ai.jmeteragent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import org.apache.jmeter.testelement.TestPlan;
import org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy;

/**
 * Enhanced AI Analysis Panel with Test Plan Integration
 * Provides advanced analysis and fix application capabilities
 */
public class AiAnalysisPanel extends JPanel {
    
    private AiJMeterPlugin plugin;
    private JTextArea analysisArea;
    private JTextArea suggestionsArea;
    private JButton analyzeButton;
    private JButton applyFixButton;
    private JLabel statusLabel;
    private JComboBox<String> fixTypeCombo;
    private JTextField fixParametersField;
    private JCheckBox privacyModeCheckbox;
    
    public AiAnalysisPanel(AiJMeterPlugin plugin) {
        this.plugin = plugin;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        // Analysis area for test plan details
        analysisArea = new JTextArea(15, 50);
        analysisArea.setLineWrap(true);
        analysisArea.setWrapStyleWord(true);
        analysisArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        analysisArea.setEditable(false);
        analysisArea.setText("Test plan analysis will appear here...\n\nClick 'Analyze Test Plan' to start.");
        
        // Suggestions area for AI recommendations
        suggestionsArea = new JTextArea(15, 50);
        suggestionsArea.setLineWrap(true);
        suggestionsArea.setWrapStyleWord(true);
        suggestionsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        suggestionsArea.setEditable(false);
        suggestionsArea.setText("AI suggestions will appear here...\n\nAnalyze your test plan to get intelligent recommendations.");
        
        // Control buttons
        analyzeButton = new JButton("🔍 Analyze Test Plan");
        analyzeButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        
        applyFixButton = new JButton("⚡ Apply Fix");
        applyFixButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        applyFixButton.setEnabled(false);
        
        // Fix type selection
        String[] fixTypes = {
            "CSV_DATA_SET", "REGEX_EXTRACTOR", "XPATH_EXTRACTOR", 
            "PARAMETERIZATION", "JSR223_PREPROCESSOR", "JSR223_POSTPROCESSOR"
        };
        fixTypeCombo = new JComboBox<>(fixTypes);
        fixParametersField = new JTextField(30);
        
        // Privacy mode toggle
        privacyModeCheckbox = new JCheckBox("🔒 Privacy Mode (Local LLM)");
        privacyModeCheckbox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        
        // Status label
        statusLabel = new JLabel("Ready to analyze");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create main content panel with split layout
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(600);
        splitPane.setResizeWeight(0.5);
        
        // Left panel for test plan analysis
        JPanel leftPanel = createTestPlanPanel();
        splitPane.setLeftComponent(leftPanel);
        
        // Right panel for AI suggestions
        JPanel rightPanel = createSuggestionsPanel();
        splitPane.setRightComponent(rightPanel);
        
        // Bottom panel for controls
        JPanel bottomPanel = createControlPanel();
        
        add(splitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createTestPlanPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("📊 Test Plan Analysis"));
        
        JScrollPane scrollPane = new JScrollPane(analysisArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createSuggestionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("🧠 AI Suggestions"));
        
        JScrollPane scrollPane = new JScrollPane(suggestionsArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Top row with buttons and privacy toggle
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRow.add(analyzeButton);
        topRow.add(applyFixButton);
        topRow.add(privacyModeCheckbox);
        topRow.add(statusLabel);
        
        // Bottom row with fix controls
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomRow.add(new JLabel("Fix Type:"));
        bottomRow.add(fixTypeCombo);
        bottomRow.add(new JLabel("Parameters:"));
        bottomRow.add(fixParametersField);
        
        panel.add(topRow, BorderLayout.NORTH);
        panel.add(bottomRow, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void setupEventHandlers() {
        analyzeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                analyzeTestPlan();
            }
        });
        
        applyFixButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applySelectedFix();
            }
        });
        
        privacyModeCheckbox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updatePrivacyMode();
            }
        });
    }
    
    private void analyzeTestPlan() {
        try {
            // Update UI to show analysis in progress
            analyzeButton.setEnabled(false);
            analyzeButton.setText("🔄 Analyzing...");
            statusLabel.setText("Analyzing test plan...");
            
            // Perform analysis in a separate thread
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    try {
                        // Get current test plan
                        TestPlan testPlan = plugin.getCurrentTestPlan();
                        if (testPlan == null) {
                            analysisArea.setText("❌ No test plan found. Please create or open a test plan first.");
                            return;
                        }
                        
                        // Analyze test plan
                        String analysis = analyzeTestPlanStructure(testPlan);
                        analysisArea.setText(analysis);
                        
                        // Get AI suggestions
                        boolean useLocalLLM = privacyModeCheckbox.isSelected();
                        String suggestions = plugin.getAiService().getSuggestions(analysis, useLocalLLM);
                        suggestionsArea.setText(suggestions);
                        
                        // Enable apply fix button if suggestions are available
                        applyFixButton.setEnabled(true);
                        statusLabel.setText("Analysis completed - Ready to apply fixes");
                        
                    } catch (Exception e) {
                        analysisArea.setText("❌ Error during analysis: " + e.getMessage());
                        suggestionsArea.setText("❌ Error getting AI suggestions: " + e.getMessage());
                        statusLabel.setText("Analysis failed");
                    } finally {
                        analyzeButton.setEnabled(true);
                        analyzeButton.setText("🔍 Analyze Test Plan");
                    }
                }
            });
            
        } catch (Exception e) {
            analysisArea.setText("❌ Error during analysis: " + e.getMessage());
            statusLabel.setText("Analysis failed");
            analyzeButton.setEnabled(true);
            analyzeButton.setText("🔍 Analyze Test Plan");
        }
    }
    
    private String analyzeTestPlanStructure(TestPlan testPlan) {
        StringBuilder analysis = new StringBuilder();
        analysis.append("📊 Test Plan Analysis Report\n");
        analysis.append("=" .repeat(50) + "\n\n");

        try {
            // Analyze HTTP samplers
            List<org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy> samplers = plugin.getHttpSamplers();
            analysis.append("🔍 HTTP Samplers Found: " + samplers.size() + "\n\n");
            for (org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy sampler : samplers) {
                analysis.append("📝 Sampler: " + sampler.getName() + "\n");
                analysis.append("   URL: " + sampler.getDomain() + sampler.getPath() + "\n");
                analysis.append("   Method: " + sampler.getMethod() + "\n");

                String path = sampler.getPath();
                if (path != null && (path.contains("=") || path.matches(".*\\d+.*"))) {
                    analysis.append("   ⚠️  Hardcoded values detected: " + path + "\n");
                }
                analysis.append("\n");
            }

            // Check for missing elements
            analysis.append("🔧 Configuration Analysis:\n");
            analysis.append("   - Thread Groups: " + countThreadGroups() + "\n");
            analysis.append("   - CSV Data Sets: " + countCsvDataSets() + "\n");
            analysis.append("   - Regex Extractors: " + countRegexExtractors() + "\n");
            analysis.append("   - Assertions: " + countAssertions() + "\n");

            // === New: local correlation finder ===
            analysis.append("\n🔗 Correlation Candidates (local analysis)\n");
            analysis.append(plugin.findDynamicValuesByComparingThreadGroups());

        } catch (Exception e) {
            analysis.append("❌ Error analyzing test plan: " + e.getMessage());
        }

        return analysis.toString();
    }
    
    private void applySelectedFix() {
        try {
            String fixType = (String) fixTypeCombo.getSelectedItem();
            String parameters = fixParametersField.getText();
            
            if (parameters.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter parameters for the fix.", 
                    "Missing Parameters", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Apply the fix
            plugin.applySuggestedFix(fixType, parameters);
            
            JOptionPane.showMessageDialog(this, 
                "Fix applied successfully!\n\n" + fixType + " has been added to your test plan.", 
                "Fix Applied", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh analysis
            analyzeTestPlan();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error applying fix: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updatePrivacyMode() {
        boolean useLocalLLM = privacyModeCheckbox.isSelected();
        if (useLocalLLM) {
            statusLabel.setText("Privacy mode enabled - Using local LLM");
        } else {
            statusLabel.setText("Cloud mode enabled - Using OpenAI API");
        }
    }
    
    // Helper methods for counting elements
    private int countThreadGroups() {
        return plugin.countThreadGroups();
    }
    
    private int countCsvDataSets() {
        return plugin.countCsvDataSets();
    }
    
    private int countRegexExtractors() {
        return plugin.countRegexExtractors();
    }
    
    private int countAssertions() {
        return plugin.countAssertions();
    }
}
