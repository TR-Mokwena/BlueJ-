package extension;

import bluej.extensions2.BlueJ;
import bluej.extensions2.Extension;
import bluej.extensions2.MenuGenerator;
import extension.ui.ExplainDialog;
import extension.ui.GenerateMethodDialog;
import extension.ui.GenerateJavaDocDialog;

import javax.swing.*;

/**
 * BlueJAIAssistant – Main extension entry point (v2.0).
 *
 * Discovered by BlueJ via the service-loader file at:
 *   META-INF/services/bluej.extensions2.Extension
 *
 * Injects an "AI Assistant" top-level menu into BlueJ's menu bar:
 *
 *   AI Assistant
 *    ├── Explain Code        → ExplainDialog
 *    ├── Generate Method     → GenerateMethodDialog
 *    └── Generate JavaDoc    → GenerateJavaDocDialog
 */
public class BlueJAIAssistant extends Extension {

    private static final String EXTENSION_NAME    = "BlueJ AI Assistant";
    private static final String EXTENSION_VERSION = "2.0.0";

    // -------------------------------------------------------------------------
    // Extension lifecycle
    // -------------------------------------------------------------------------

    @Override
    public void startup(BlueJ blueJ) {
        blueJ.setMenuGenerator(new AIMenuGenerator());
    }

    @Override
    public void terminate() { /* nothing to release */ }

    // -------------------------------------------------------------------------
    // Metadata
    // -------------------------------------------------------------------------

    @Override public boolean isCompatible() { return true; }
    @Override public String  getVersion()   { return EXTENSION_VERSION; }
    @Override public String  getName()      { return EXTENSION_NAME; }

    // -------------------------------------------------------------------------
    // Inner class: MenuGenerator
    // -------------------------------------------------------------------------

    /**
     * Builds the "AI Assistant" JMenu each time BlueJ (re)constructs its menu bar.
     */
    private static class AIMenuGenerator extends MenuGenerator {

        @Override
        public JMenuItem getToolsMenuItem(bluej.extensions2.BPackage context) {

            JMenu aiMenu = new JMenu("AI Assistant");

            // ── Explain Code ──────────────────────────────────────────────
            JMenuItem explainItem = new JMenuItem("Explain Code");
            explainItem.setToolTipText("Get a beginner-friendly explanation of any Java code");
            explainItem.addActionListener(e ->
                SwingUtilities.invokeLater(() -> new ExplainDialog(null).setVisible(true))
            );

            // ── Generate Method ───────────────────────────────────────────
            JMenuItem generateMethodItem = new JMenuItem("Generate Method");
            generateMethodItem.setToolTipText("Describe a method in plain English and have AI write it");
            generateMethodItem.addActionListener(e ->
                SwingUtilities.invokeLater(() -> new GenerateMethodDialog(null).setVisible(true))
            );

            // ── Generate JavaDoc ──────────────────────────────────────────
            JMenuItem generateJavaDocItem = new JMenuItem("Generate JavaDoc");
            generateJavaDocItem.setToolTipText("Auto-generate Javadoc comments for your methods and classes");
            generateJavaDocItem.addActionListener(e ->
                SwingUtilities.invokeLater(() -> new GenerateJavaDocDialog(null).setVisible(true))
            );

            aiMenu.add(explainItem);
            aiMenu.add(generateMethodItem);
            aiMenu.add(generateJavaDocItem);

            return aiMenu;
        }
    }
}
