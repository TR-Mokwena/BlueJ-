package extension.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * GenerateMethodDialog – "Generate Method" feature dialog.
 *
 * The user describes what they want a method to do (plain English or a short
 * specification), optionally specifies a method name and return type, and the
 * AI generates a complete, commented Java method ready to paste into a class.
 *
 * Layout:
 * ┌──────────────────────────────────────────────────┐
 * │  AI Assistant – Generate Method                  │
 * │  ────────────────────────────────────────────    │
 * │  Describe what the method should do:             │
 * │  ┌──────────────────────────────────────────┐    │
 * │  │  <description text area – ~4 rows>       │    │
 * │  └──────────────────────────────────────────┘    │
 * │  Method name (optional):  [________________]     │
 * │  Return type (optional):  [________________]     │
 * │  Context class code (optional – paste class):    │
 * │  ┌──────────────────────────────────────────┐    │
 * │  │  <class context code area – ~6 rows>     │    │
 * │  └──────────────────────────────────────────┘    │
 * │                        [Cancel] [Generate ▶]     │
 * └──────────────────────────────────────────────────┘
 *
 * Extends {@link BaseAIDialog} – all HTTP/SwingWorker boilerplate lives there.
 */
public class GenerateMethodDialog extends BaseAIDialog {

    // -------------------------------------------------------------------------
    // Input components
    // -------------------------------------------------------------------------

    /** Plain-English description of the desired method behaviour. */
    private JTextArea descriptionArea;

    /** Optional suggested method name. */
    private JTextField nameField;

    /** Optional return type hint (e.g. {@code int}, {@code List<String>}). */
    private JTextField returnTypeField;

    /** Optional: user may paste the surrounding class so the AI has context. */
    private JTextArea contextArea;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * @param owner parent frame – may be null when launched from a menu action
     */
    public GenerateMethodDialog(Frame owner) {
        super(owner, "AI Assistant – Generate Method");
        // Slightly taller to accommodate the extra fields
        setSize(720, 580);
    }

    // -------------------------------------------------------------------------
    // BaseAIDialog contract
    // -------------------------------------------------------------------------

    @Override
    protected String getInstruction() {
        return "Describe the method you want generated:";
    }

    @Override
    protected String getActionLabel() {
        return "Generate ▶";
    }

    @Override
    protected String getLoadingMessage() {
        return "Generating your Java method…";
    }

    @Override
    protected String getResultTitle() {
        return "Generated Method";
    }

    /**
     * Build a stacked panel:
     *   description area → name/return-type row → context area
     */
    @Override
    protected JPanel buildInputPanel() {
        // ---- Description area (required) ------------------------------------
        descriptionArea = new JTextArea(4, 0);
        descriptionArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        String descPlaceholder = "e.g. A method that takes a list of integers and returns the sum of all even numbers";
        descriptionArea.setText(descPlaceholder);
        descriptionArea.setForeground(Color.GRAY);
        descriptionArea.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (descriptionArea.getText().equals(descPlaceholder)) {
                    descriptionArea.setText("");
                    descriptionArea.setForeground(UIManager.getColor("TextArea.foreground"));
                }
            }
        });
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        // ---- Optional hints row (name + return type) ------------------------
        nameField       = new JTextField();
        returnTypeField = new JTextField();

        JLabel nameLabel       = new JLabel("Method name (optional):");
        JLabel returnTypeLabel = new JLabel("Return type (optional):");

        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 12f));
        returnTypeLabel.setFont(returnTypeLabel.getFont().deriveFont(Font.PLAIN, 12f));

        JPanel hintsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 0, 4, 8);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        hintsPanel.add(nameLabel, gc);
        gc.gridx = 1; gc.weightx = 0.5; gc.fill = GridBagConstraints.HORIZONTAL;
        hintsPanel.add(nameField, gc);

        gc.gridx = 2; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        hintsPanel.add(returnTypeLabel, gc);
        gc.gridx = 3; gc.weightx = 0.5; gc.fill = GridBagConstraints.HORIZONTAL;
        hintsPanel.add(returnTypeField, gc);

        // ---- Context code area (optional) -----------------------------------
        Object[] ctxParts = buildCodeArea("// Optional: paste your class here so the AI understands the context…");
        contextArea = (JTextArea) ctxParts[0];
        contextArea.setRows(6);
        JScrollPane ctxScroll = (JScrollPane) ctxParts[1];

        JLabel ctxLabel = new JLabel("Class context (optional – helps the AI match your style):");
        ctxLabel.setFont(ctxLabel.getFont().deriveFont(Font.PLAIN, 12f));

        // ---- Assemble -------------------------------------------------------
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets     = new Insets(0, 0, 6, 0);
        c.fill       = GridBagConstraints.BOTH;
        c.weightx    = 1.0;
        c.gridx      = 0;

        c.gridy = 0; c.weighty = 0.35; panel.add(descScroll,  c);
        c.gridy = 1; c.weighty = 0.0;  c.fill = GridBagConstraints.HORIZONTAL;
                                        panel.add(hintsPanel,  c);
        c.gridy = 2; c.weighty = 0.0;  panel.add(ctxLabel,    c);
        c.gridy = 3; c.weighty = 0.65; c.fill = GridBagConstraints.BOTH;
                                        panel.add(ctxScroll,   c);

        return panel;
    }

    /**
     * Validate the description field (required); name/return-type are optional.
     *
     * @return the description text, or null if the field is empty
     */
    @Override
    protected String getInputCode() {
        String desc = descriptionArea.getText().trim();
        String ctxPlaceholder = "// Optional: paste your class here so the AI understands the context…";
        if (desc.isEmpty() || desc.startsWith("e.g. A method that")) {
            JOptionPane.showMessageDialog(
                this,
                "Please describe what the method should do before generating.",
                "No Description Provided",
                JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return desc;
    }

    /**
     * Build a structured prompt that includes the description, optional hints,
     * and optional class context.
     *
     * @param description the plain-English method description
     * @return full prompt for the AI
     */
    @Override
    protected String buildPrompt(String description) {
        StringBuilder sb = new StringBuilder();
        sb.append("Generate a complete Java method for a student project.\n\n");
        sb.append("Description: ").append(description).append("\n");

        String name = nameField.getText().trim();
        if (!name.isEmpty()) {
            sb.append("Preferred method name: ").append(name).append("\n");
        }

        String returnType = returnTypeField.getText().trim();
        if (!returnType.isEmpty()) {
            sb.append("Return type: ").append(returnType).append("\n");
        }

        String ctx = contextArea.getText().trim();
        String ctxPlaceholder = "// Optional: paste your class here so the AI understands the context…";
        if (!ctx.isEmpty() && !ctx.equals(ctxPlaceholder)) {
            sb.append("\nSurrounding class for context:\n").append(ctx).append("\n");
        }

        sb.append("\nRequirements:\n");
        sb.append("1. Write the full method with correct Java syntax\n");
        sb.append("2. Add a Javadoc comment above the method\n");
        sb.append("3. Use clear, readable variable names\n");
        sb.append("4. Handle edge cases (null, empty, out-of-range inputs)\n");
        sb.append("5. After the method, briefly explain what each part does\n");

        return sb.toString();
    }
}
