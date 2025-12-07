package com.ai.jmeteragent;

import org.apache.jmeter.gui.plugin.MenuCreator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.swing.*;
import java.awt.Window;

/**
 * Menu creator for AI JMeter Assistant plugin.
 * Creates and manages menu items in JMeter's UI.
 */
public class AIAssistantMenu implements MenuCreator {

    private static final Logger log = LoggerFactory.getLogger(AIAssistantMenu.class);
    private static final String AI_CONFIG = "ai_config";
    private static final String MENU_LABEL = "AI Assistant Configuration...";
    private static final String TOOLTIP = "Configure AI Assistant settings for JMeter";

    @Override
    public JMenuItem[] getMenuItemsAtLocation(MENU_LOCATION location) {
        try {
            if (location == MENU_LOCATION.TOOLS) {
                JMenuItem configItem = new JMenuItem(MENU_LABEL);
                configItem.setName(AI_CONFIG);
                configItem.setToolTipText(TOOLTIP);
                configItem.addActionListener(e -> showConfigDialog());
                return new JMenuItem[]{configItem};
            }
            return new JMenuItem[0];
        } catch (Exception e) {
            log.error("Error creating menu items", e);
            return new JMenuItem[0];
        }
    }

    @Override
    public JMenu[] getTopLevelMenus() {
        return new JMenu[0];
    }

    @Override
    public boolean localeChanged(MenuElement menu) {
        return false;
    }

    @Override
    public void localeChanged() {
        // NOOP
    }

    private void showConfigDialog() {
        try {
            // For JMeter 5.5 compatibility
            SwingUtilities.invokeLater(() -> {
                AiConfigDialog dialog = new AiConfigDialog(AiService.getInstance());
                dialog.setLocationRelativeTo(null);
                dialog.setVisible(true);
            });
        } catch (Exception e) {
            log.error("Error showing config dialog", e);
            JOptionPane.showMessageDialog(
                null,
                "Error opening configuration: " + e.getMessage(),
                "Configuration Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
