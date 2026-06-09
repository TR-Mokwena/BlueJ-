package extension.ui;

import bluej.extensions2.BPackage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * GenerateClassDialog – "Generate Class" feature dialog.
 *
 * The user describes a class in plain English; the AI generates a complete
 * .java file which is written directly into the open BlueJ project.
 *
 * Layout:
 * ┌──────────────────────────────────────────────────┐
 * │  AI Assistant – Generate Class                   │
 * │  ────────────────────────────────────────────    │
 * │  Describe the class you want generated:          │
 * │  ┌──────────────────────────────────────────┐    │
 * │  │  <description text area>                 │    │
 * │  └──────────────────────────────────────────┘    │
 * │  Class name (optional): [________________]       │
 * │  ☐ Include main method                           │
 * │                        [Cancel] [Generate ▶]     │
 * └──────────────────────────────────────────────────┘
 */
public class GenerateClassDialog extends BaseAIDialog {

    private JTextArea  descriptionArea;
    private JTextField classNameField;
    private JCheckBox  mainMethodCheckBox;

    /** The open BlueJ project package – may be null if no project is open. */
    private final BPackage pkg;

    public GenerateClassDialog(Frame owner, BPackage pkg) {
        super(owner, "AI Assistant – Generate Class");
        this.pkg = pkg;
        setSize(720, 520);
    }

    @Override protected String getInstruction()    { return "Describe the class you want generated:"; }
    @Override protected String getActionLabel()    { return "Generate ▶"; }
    @Override protected String getLoadingMessage() { return "Generating your Java class…"; }
    @Override protected String getResultTitle()    { return "Generated Class"; }

    @Override
    protected JPanel buildInputPanel() {
        // ---- Description area -----------------------------------------------
        descriptionArea = new JTextArea(5, 0);
        descriptionArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        String placeholder = "e.g. A Student class with name, age, and grade fields. "
                           + "Include getters, setters, a constructor, and a toString method.";
        descriptionArea.setText(placeholder);
        descriptionArea.setForeground(Color.GRAY);
        descriptionArea.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (descriptionArea.getText().equals(placeholder)) {
                    descriptionArea.setText("");
                    descriptionArea.setForeground(UIManager.getColor("TextArea.foreground"));
                }
            }
        });
        JScrollPane descScroll = new JScrollPane(descriptionArea);

        // ---- Class name + main method row -----------------------------------
        classNameField = new JTextField();
        JLabel nameLabel = new JLabel("Class name (optional):");
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 12f));

        mainMethodCheckBox = new JCheckBox("Include main method");
        mainMethodCheckBox.setFont(mainMethodCheckBox.getFont().deriveFont(Font.PLAIN, 12f));

        JPanel optionsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(6, 0, 2, 8);
        gc.anchor  = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        optionsPanel.add(nameLabel, gc);
        gc.gridx = 1; gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;
        optionsPanel.add(classNameField, gc);
        gc.gridx = 0; gc.gridy = 1; gc.gridwidth = 2; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        optionsPanel.add(mainMethodCheckBox, gc);

        // ---- Project status label -------------------------------------------
        JLabel statusLabel = new JLabel(pkg != null
                ? "File will be saved to the open BlueJ project."
                : "No project open — result will be shown for manual copy.");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.ITALIC, 11f));
        statusLabel.setForeground(pkg != null ? new Color(0, 128, 0) : Color.GRAY);

        // ---- Assemble -------------------------------------------------------
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill  = GridBagConstraints.BOTH;
        c.weightx = 1.0;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 4, 0);

        c.gridy = 0; c.weighty = 1.0; panel.add(descScroll,    c);
        c.gridy = 1; c.weighty = 0.0; panel.add(optionsPanel,  c);
        c.gridy = 2;                   panel.add(statusLabel,   c);

        return panel;
    }

    @Override
    protected String getInputCode() {
        String desc = descriptionArea.getText().trim();
        String placeholder = "e.g. A Student class with name, age, and grade fields. "
                           + "Include getters, setters, a constructor, and a toString method.";
        if (desc.isEmpty() || desc.equals(placeholder)) {
            JOptionPane.showMessageDialog(this,
                "Please describe the class before generating.",
                "No Description Provided",
                JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return desc;
    }

    @Override
    protected String buildPrompt(String description) {
        StringBuilder sb = new StringBuilder();
        sb.append("Generate a complete Java class for a student project.\n\n");
        sb.append("Description: ").append(description).append("\n");

        String name = classNameField.getText().trim();
        if (!name.isEmpty()) {
            sb.append("Class name: ").append(name).append("\n");
        }

        if (mainMethodCheckBox.isSelected()) {
            sb.append("Include a main method that demonstrates the class.\n");
        }

        sb.append("\nRequirements:\n");
        sb.append("1. Return ONLY the Java source code — no explanation, no markdown fences\n");
        sb.append("2. The class must compile with Java 17\n");
        sb.append("3. Add Javadoc comments for the class and every public method\n");
        sb.append("4. Use clear, readable variable names\n");
        sb.append("5. Handle edge cases (null checks, validation where appropriate)\n");

        return sb.toString();
    }

    /**
     * Override default behaviour: write the generated code to a .java file
     * in the open BlueJ project, then reload. Falls back to ResultDialog if
     * no project is open or the write fails.
     */
    @Override
    protected void onResult(String result) {
        String code = stripMarkdownFences(result);

        if (pkg == null) {
            dispose();
            new ResultDialog(null, getResultTitle(), code).setVisible(true);
            return;
        }

        try {
            String className = extractClassName(code);
            File   projectDir = pkg.getDir();
            File   javaFile   = new File(projectDir, className + ".java");

            Files.writeString(javaFile.toPath(), code);
            pkg.reload();
            dispose();

            JOptionPane.showMessageDialog(null,
                className + ".java has been added to your project.",
                "Class Generated",
                JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            // Write failed — fall back to showing the code so the user isn't left with nothing
            dispose();
            new ResultDialog(null, getResultTitle(), code).setVisible(true);
            JOptionPane.showMessageDialog(null,
                "Could not save file automatically:\n" + ex.getMessage()
              + "\n\nThe generated code is shown below — copy it manually.",
                "Save Failed",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Extract the public class name from generated Java source. */
    private static String extractClassName(String code) {
        Matcher m = Pattern.compile("public\\s+class\\s+(\\w+)").matcher(code);
        return m.find() ? m.group(1) : "GeneratedClass";
    }

    /** Strip ```java ... ``` or ``` ... ``` fences the AI sometimes adds. */
    private static String stripMarkdownFences(String text) {
        return text.replaceAll("(?s)^```(?:java)?\\s*", "")
                   .replaceAll("(?s)```\\s*$", "")
                   .trim();
    }
}
