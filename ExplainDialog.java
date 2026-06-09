package extension.ui;

import javax.swing.*;
import java.awt.*;

/**
 * ExplainDialog – "Explain Code" feature dialog.
 *
 * The user pastes any Java code snippet; the AI returns a beginner-friendly
 * breakdown covering what it does, how it works, key concepts, and improvements.
 *
 * Extends {@link BaseAIDialog} – all HTTP/SwingWorker/loading-spinner logic
 * lives there; this class only provides the prompt wording and input panel.
 */
public class ExplainDialog extends BaseAIDialog {

    // -------------------------------------------------------------------------
    // Input component
    // -------------------------------------------------------------------------

    /** Monospaced code-paste area. */
    private JTextArea codeArea;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * @param owner parent frame – may be null when launched from a menu action
     */
    public ExplainDialog(Frame owner) {
        super(owner, "AI Assistant – Explain Code");
    }

    // -------------------------------------------------------------------------
    // BaseAIDialog contract
    // -------------------------------------------------------------------------

    @Override
    protected String getInstruction() {
        return "Paste your Java code below, then click Explain:";
    }

    @Override
    protected String getActionLabel() {
        return "Explain ▶";
    }

    @Override
    protected String getLoadingMessage() {
        return "Asking AI to explain your code…";
    }

    @Override
    protected String getResultTitle() {
        return "AI Explanation";
    }

    /**
     * Build the centre panel: a single full-height scrollable code area.
     */
    @Override
    protected JPanel buildInputPanel() {
        Object[] parts = buildCodeArea("// Paste your Java code here…");
        codeArea = (JTextArea) parts[0];
        JScrollPane scroll = (JScrollPane) parts[1];

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Return trimmed code text, or null (+ warning) if the field is empty.
     */
    @Override
    protected String getInputCode() {
        String text = codeArea.getText().trim();
        if (text.isEmpty() || text.equals("// Paste your Java code here…")) {
            JOptionPane.showMessageDialog(
                this,
                "Please paste some Java code before clicking Explain.",
                "No Code Provided",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return text;
    }

    /**
     * Build the "explain to a beginner" prompt.
     *
     * @param code the raw Java source pasted by the user
     * @return full prompt string
     */
    @Override
    protected String buildPrompt(String code) {
        return "Explain this Java code to a beginner student. Include:\n"
             + "1. What the code does\n"
             + "2. How it works\n"
             + "3. Important Java concepts used\n"
             + "4. Potential improvements\n\n"
             + "Code:\n" + code;
    }
}
