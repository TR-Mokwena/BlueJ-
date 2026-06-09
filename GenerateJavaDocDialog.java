package extension.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * GenerateJavaDocDialog – "Generate JavaDoc" feature dialog.
 *
 * The user pastes one or more Java methods (or an entire class); the AI
 * generates complete, professional Javadoc comments for every method it finds.
 * The result is the original code with Javadoc inserted, ready to paste back.
 *
 * Layout:
 * ┌──────────────────────────────────────────────────┐
 * │  AI Assistant – Generate JavaDoc                 │
 * │  ────────────────────────────────────────────    │
 * │  Paste Java code to document:                    │
 * │  ┌──────────────────────────────────────────┐    │
 * │  │  <scrollable code area>                  │    │
 * │  └──────────────────────────────────────────┘    │
 * │  Documentation style:                            │
 * │  ○ Standard Javadoc   ○ Verbose (full detail)    │
 * │  ○ Brief (one-liners)                            │
 * │                        [Cancel] [Document ▶]     │
 * └──────────────────────────────────────────────────┘
 *
 * Extends {@link BaseAIDialog} – all HTTP/SwingWorker boilerplate lives there.
 */
public class GenerateJavaDocDialog extends BaseAIDialog {

    // -------------------------------------------------------------------------
    // Input components
    // -------------------------------------------------------------------------

    /** Code to be documented. */
    private JTextArea codeArea;

    /** Radio group controlling documentation verbosity. */
    private JRadioButton styleStandard;
    private JRadioButton styleVerbose;
    private JRadioButton styleBrief;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * @param owner parent frame – may be null when launched from a menu action
     */
    public GenerateJavaDocDialog(Frame owner) {
        super(owner, "AI Assistant – Generate JavaDoc");
    }

    // -------------------------------------------------------------------------
    // BaseAIDialog contract
    // -------------------------------------------------------------------------

    @Override
    protected String getInstruction() {
        return "Paste Java methods or a full class to generate Javadoc comments:";
    }

    @Override
    protected String getActionLabel() {
        return "Document ▶";
    }

    @Override
    protected String getLoadingMessage() {
        return "Generating Javadoc comments…";
    }

    @Override
    protected String getResultTitle() {
        return "Generated JavaDoc";
    }

    /**
     * Build the input panel: code area on top, style radio buttons below.
     */
    @Override
    protected JPanel buildInputPanel() {
        // ---- Code area ------------------------------------------------------
        Object[] parts = buildCodeArea("// Paste your Java methods or class here…");
        codeArea = (JTextArea) parts[0];
        JScrollPane scroll = (JScrollPane) parts[1];

        // ---- Style radio buttons --------------------------------------------
        styleStandard = new JRadioButton("Standard Javadoc", true);  // default
        styleVerbose  = new JRadioButton("Verbose (full detail)");
        styleBrief    = new JRadioButton("Brief (one-liners)");

        ButtonGroup group = new ButtonGroup();
        group.add(styleStandard);
        group.add(styleVerbose);
        group.add(styleBrief);

        JLabel styleLabel = new JLabel("Documentation style:");
        styleLabel.setFont(styleLabel.getFont().deriveFont(Font.PLAIN, 12f));

        JPanel radioRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        radioRow.add(styleStandard);
        radioRow.add(styleVerbose);
        radioRow.add(styleBrief);

        JPanel stylePanel = new JPanel(new BorderLayout(0, 4));
        stylePanel.setBorder(new EmptyBorder(6, 0, 0, 0));
        stylePanel.add(styleLabel, BorderLayout.NORTH);
        stylePanel.add(radioRow,   BorderLayout.CENTER);

        // ---- Assemble -------------------------------------------------------
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.add(scroll,       BorderLayout.CENTER);
        panel.add(stylePanel,   BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Validate that the code area has content.
     *
     * @return the code text, or null if empty
     */
    @Override
    protected String getInputCode() {
        String text = codeArea.getText().trim();
        if (text.isEmpty() || text.equals("// Paste your Java methods or class here…")) {
            JOptionPane.showMessageDialog(
                this,
                "Please paste some Java code before generating Javadoc.",
                "No Code Provided",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return text;
    }

    /**
     * Build the documentation prompt, incorporating the selected style.
     *
     * @param code the Java source to document
     * @return full prompt string
     */
    @Override
    protected String buildPrompt(String code) {
        String style;
        if (styleVerbose.isSelected()) {
            style = "verbose – include @param, @return, @throws, @see, and implementation notes "
                  + "with full sentences explaining every parameter and edge case";
        } else if (styleBrief.isSelected()) {
            style = "brief – one-sentence Javadoc per method, @param and @return tags only, "
                  + "no lengthy explanations";
        } else {
            style = "standard – concise but complete: one summary sentence, @param for every "
                  + "parameter, @return if non-void, @throws for declared exceptions";
        }

        return "Generate Javadoc comments for the following Java code.\n\n"
             + "Style: " + style + "\n\n"
             + "Requirements:\n"
             + "1. Add a Javadoc comment above EVERY method, constructor, and class declaration\n"
             + "2. Do NOT modify the actual code – only add /** ... */ comment blocks\n"
             + "3. Return the COMPLETE code with all Javadoc comments inserted\n"
             + "4. For fields, add a single-line /** field description */ comment\n"
             + "5. Use correct Javadoc tags: @param, @return, @throws, @author (use 'Student')\n\n"
             + "Java code to document:\n"
             + code;
    }
}
