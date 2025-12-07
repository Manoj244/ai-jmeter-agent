package com.ai.jmeteragent;

import javax.swing.*;
import java.awt.*;

public class UiPanel extends JPanel {

    private JTextArea scriptArea;
    private JTextArea resultArea;
    private JButton analyzeButton;
    private JLabel statusLabel;

    public UiPanel() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        // Initialize text areas with better defaults
        scriptArea = new JTextArea(20, 40);
        scriptArea.setLineWrap(true);
        scriptArea.setWrapStyleWord(true);
        scriptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        scriptArea.setText("Paste your JMX XML content here...\n\nExample:\n<HTTPSamplerProxy testname=\"Sample Request\">\n  <stringProp name=\"HTTPSampler.path\">/api/endpoint</stringProp>\n</HTTPSamplerProxy>");
        
        resultArea = new JTextArea(20, 40);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        resultArea.setEditable(false);
        resultArea.setText("AI analysis results will appear here...\n\nClick 'Analyze Script' to start the analysis.");
        
        // Initialize button
        analyzeButton = new JButton("🔍 Analyze Script");
        analyzeButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        analyzeButton.setPreferredSize(new Dimension(150, 40));
        
        // Initialize status label
        statusLabel = new JLabel("Ready to analyze");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create main content panel with split layout
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setResizeWeight(0.5);
        
        // Left panel for script input
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("JMX Script Input"));
        leftPanel.add(new JScrollPane(scriptArea), BorderLayout.CENTER);
        
        // Right panel for results
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("AI Analysis Results"));
        rightPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        
        // Bottom panel for button and status
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(analyzeButton, BorderLayout.WEST);
        bottomPanel.add(statusLabel, BorderLayout.EAST);
        
        add(splitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        analyzeButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                analyzeScript();
            }
        });
    }

    private void analyzeScript() {
        try {
            String jmx = scriptArea.getText();
            if (jmx == null || jmx.trim().isEmpty()) {
                resultArea.setText("❌ Error: Please paste your JMX content in the left panel first.");
                statusLabel.setText("Error: No content to analyze");
                return;
            }
            
            // Update UI to show analysis in progress
            analyzeButton.setEnabled(false);
            analyzeButton.setText("🔄 Analyzing...");
            statusLabel.setText("Analyzing script...");
            resultArea.setText("🔄 Analyzing script... Please wait.\n\nThis may take a few moments depending on script complexity and AI response time.");
            resultArea.setCaretPosition(0);
            
            // Perform analysis in a separate thread to avoid blocking UI
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    try {
                        String result = JmxAnalyzer.analyze(jmx);
                        resultArea.setText(result);
                        resultArea.setCaretPosition(0);
                        statusLabel.setText("Analysis completed");
                    } catch (Exception e) {
                        resultArea.setText("❌ Error during analysis: " + e.getMessage());
                        statusLabel.setText("Analysis failed");
                    } finally {
                        // Re-enable button
                        analyzeButton.setEnabled(true);
                        analyzeButton.setText("🔍 Analyze Script");
                    }
                }
            });
            
        } catch (Exception e) {
            resultArea.setText("❌ Error during analysis: " + e.getMessage());
            statusLabel.setText("Analysis failed");
            analyzeButton.setEnabled(true);
            analyzeButton.setText("🔍 Analyze Script");
        }
    }
}
