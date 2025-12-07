package com.ai.jmeteragent;

import org.apache.jmeter.gui.GuiPackage;
import org.apache.jmeter.gui.MainFrame;
import org.apache.jmeter.testelement.TestPlan;
import org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Enhanced AI JMeter Agent - Full Integration Plugin
 * Integrates directly into JMeter GUI with advanced AI analysis capabilities
 */
public class AiJMeterPlugin implements ActionListener {
    private static final Logger log = LoggerFactory.getLogger(AiJMeterPlugin.class);
    private static final String PLUGIN_NAME = "AI JMeter Agent";
    private static final String MENU_ITEM_NAME = "AI Assistant";
    private static final String CONFIG_MENU_NAME = "AI Configuration";
    
    private static AiJMeterPlugin instance;
    
    private AiAnalysisPanel analysisPanel;
    private AiConfigDialog configDialog;
    private TestPlanAnalyzer testPlanAnalyzer;
    private FixApplicator fixApplicator;
    private AiService aiService;
    private AiChatPanel aiChatPanel;
    private JSplitPane mainSplitPane;
    private Component originalRightComponent;

    public AiJMeterPlugin() {
        initializePlugin();
    }
    
    /**
     * Get singleton instance of the plugin
     */
    public static synchronized AiJMeterPlugin getInstance() {
        if (instance == null) {
            instance = new AiJMeterPlugin();
        }
        return instance;
    }
    
    /**
     * Initialize the plugin and register it with JMeter's menu system
     */
    private void initializePlugin() {
        try {
            // Initialize core services
            testPlanAnalyzer = new TestPlanAnalyzer();
            fixApplicator = new FixApplicator();
            aiService = new AiService();
            
            // Create the enhanced analysis panel
            analysisPanel = new AiAnalysisPanel(this);
            
            // Create configuration dialog
            configDialog = new AiConfigDialog(aiService);
            
            // Add to JMeter's menu system
            addToMenu();
            
            // Check if configuration exists and initialize AI Assistant panel
            if (aiService.isConfigured()) {
                log.info("Configuration found, initializing AI Assistant panel");
                initializeAiAssistantPanel();
            }
            
        } catch (Exception e) {
            log.error("Error initializing AI JMeter Plugin", e);
        }
    }
    
    /**
     * Save configuration to file
     */
    public static void saveConfiguration(AiService aiService) {
        try {
            log.info("Saving AI configuration");
            // Implementation for saving configuration
            // This is a placeholder for the actual implementation
            
            // Initialize AI Assistant panel if configured
            if (aiService.isConfigured()) {
                getInstance().initializeAiAssistantPanel();
            }
        } catch (Exception e) {
            log.error("Error saving configuration", e);
        }
    }
    
    /**
     * Initialize and show the AI Assistant panel
     */
    public void initializeAiAssistantPanel() {
        try {
            log.info("Initializing AI Assistant panel");
            
            // Get JMeter's main frame
            MainFrame mainFrame = GuiPackage.getInstance().getMainFrame();
            if (mainFrame == null) {
                log.error("Cannot find JMeter's main frame");
                return;
            }
            
            // Find the main split pane
            mainSplitPane = findMainSplitPane(mainFrame);
            if (mainSplitPane == null) {
                log.error("Cannot find JMeter's main split pane");
                return;
            }
            
            // Initialize the AI Chat Panel if not already initialized
            if (aiChatPanel == null) {
                aiChatPanel = AiChatPanel.getInstance(aiService);
            }
            
            // Save original right component
            originalRightComponent = mainSplitPane.getRightComponent();
            
            // Create AI chat panel if not exists
            if (aiChatPanel == null) {
                aiChatPanel = AiChatPanel.getInstance(aiService);
            }
            
            // Create a new split pane with original right component and AI chat panel
            JSplitPane rightSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, 
                                                      originalRightComponent, 
                                                      aiChatPanel);
            rightSplitPane.setResizeWeight(0.7); // 70% for original content, 30% for AI panel
            
            // Replace right component with new split pane
            mainSplitPane.setRightComponent(rightSplitPane);
            
            // Validate and repaint
            mainFrame.validate();
            mainFrame.repaint();
            
            log.info("AI Assistant panel initialized successfully");
            
        } catch (Exception e) {
            log.error("Error initializing AI Assistant panel", e);
        }
    }
    
    /**
     * Find the main split pane in JMeter's UI
     */
    private JSplitPane findMainSplitPane(Container container) {
        // Search for the main split pane
        for (Component comp : container.getComponents()) {
            if (comp instanceof JSplitPane) {
                return (JSplitPane) comp;
            } else if (comp instanceof Container) {
                JSplitPane result = findMainSplitPane((Container) comp);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
    
    /**
     * Add the plugin to JMeter's menu system
     */
    private void addToMenu() {
        try {
            MainFrame mainFrame = GuiPackage.getInstance().getMainFrame();
            if (mainFrame != null) {
                JMenuBar menuBar = mainFrame.getJMenuBar();
                if (menuBar != null) {
                    // Find or create Tools menu
                    JMenu toolsMenu = findOrCreateMenu(menuBar, "Tools");
                    
                    // Add AI Assistant menu item
                    JMenuItem aiMenuItem = new JMenuItem(MENU_ITEM_NAME);
                    aiMenuItem.addActionListener(this);
                    toolsMenu.add(aiMenuItem);
                    
                    // Add separator
                    toolsMenu.addSeparator();
                    
                    // Add Configuration menu item
                    JMenuItem configMenuItem = new JMenuItem(CONFIG_MENU_NAME);
                    configMenuItem.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            configDialog.setVisible(true);
                        }
                    });
                    toolsMenu.add(configMenuItem);
                }
            }
        } catch (Exception e) {
            log.error("Error adding menu item", e);
        }
    }
    
    /**
     * Find existing menu or create new one
     */
    private JMenu findOrCreateMenu(JMenuBar menuBar, String menuName) {
        for (int i = 0; i < menuBar.getMenuCount(); i++) {
            JMenu menu = menuBar.getMenu(i);
            if (menu != null && menuName.equals(menu.getText())) {
                return menu;
            }
        }
        
        // Create new menu if not found
        JMenu newMenu = new JMenu(menuName);
        menuBar.add(newMenu);
        return newMenu;
    }
    
    /**
     * Handle action events from menu items
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (MENU_ITEM_NAME.equals(e.getActionCommand())) {
            showAiAnalysisDialog();
        }
    }
    
    /**
     * Show the AI analysis dialog
     */
    private JDialog aiAnalysisDialog;
    
    private void showAiAnalysisDialog() {
        try {
            if (aiAnalysisDialog == null) {
                aiAnalysisDialog = new JDialog();
                aiAnalysisDialog.setTitle(PLUGIN_NAME);
                aiAnalysisDialog.setModal(false); // Non-modal so user can interact with JMeter
                aiAnalysisDialog.setSize(1400, 900);
                aiAnalysisDialog.setLocationRelativeTo(null);
                
                // Add window listener to clean up resources
                aiAnalysisDialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                        cleanupDialog();
                    }
                });
                
                aiAnalysisDialog.add(analysisPanel);
            }
            
            if (!aiAnalysisDialog.isVisible()) {
                aiAnalysisDialog.setVisible(true);
            } else {
                aiAnalysisDialog.toFront();
            }
            
        } catch (Exception e) {
            log.error("Error opening AI Analysis dialog", e);
            JOptionPane.showMessageDialog(null, 
                "Error opening AI Analysis dialog: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cleanupDialog() {
        if (aiAnalysisDialog != null) {
            aiAnalysisDialog.dispose();
            aiAnalysisDialog = null;
        }
    }
    
    /**
     * Get the current test plan from JMeter
     */
    public TestPlan getCurrentTestPlan() {
        return testPlanAnalyzer.getCurrentTestPlan();
    }
    
    /**
     * Get all HTTP samplers from the current test plan
     */
    public List<org.apache.jmeter.protocol.http.sampler.HTTPSamplerProxy> getHttpSamplers() {
        return testPlanAnalyzer.getHttpSamplers();
    }

    /**
     * Count thread groups in the current test plan
     */
    public int countThreadGroups() {
        try { return testPlanAnalyzer.getThreadGroups().size(); } catch (Exception e) { return 0; }
    }

    /**
     * Count CSV Data Sets in the current test plan
     */
    public int countCsvDataSets() {
        try { return testPlanAnalyzer.getCsvDataSets().size(); } catch (Exception e) { return 0; }
    }

    /**
     * Count Regex Extractors in the current test plan
     */
    public int countRegexExtractors() {
        try { return testPlanAnalyzer.getRegexExtractors().size(); } catch (Exception e) { return 0; }
    }

    /**
     * Count Assertions in the current test plan
     */
    public int countAssertions() {
        try { return testPlanAnalyzer.getAssertions().size(); } catch (Exception e) { return 0; }
    }

    /**
     * Expose correlation finder to UI components.
     */
    public String findDynamicValuesByComparingThreadGroups() {
        return testPlanAnalyzer.findDynamicValuesByComparingThreadGroups();
    }
    
    /**
     * Apply suggested fixes to the test plan
     */
    public void applySuggestedFix(String fixType, String parameters) {
        fixApplicator.applyFix(fixType, parameters);
    }
    
    /**
     * Get AI service for analysis
     */
    public AiService getAiService() {
        return aiService;
    }
    
    /**
     * Static method to initialize the plugin
     * This should be called when JMeter starts
     */
    public static void initialize() {
        try {
            new AiJMeterPlugin();
        } catch (Exception e) {
            log.error("Failed to initialize AI JMeter Plugin", e);
        }
    }
    
}
