package extension.ui;

import bluej.extensions2.BlueJ;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * GenerateProjectDialog – "Generate Project" feature dialog.
 *
 * The user describes an entire Java application; the AI generates all the
 * required .java files. Each file is written to a new project folder which
 * is then opened in BlueJ automatically.
 *
 * Layout:
 * ┌──────────────────────────────────────────────────┐
 * │  AI Assistant – Generate Project                 │
 * │  ────────────────────────────────────────────    │
 * │  Describe the project you want to build:         │
 * │  ┌──────────────────────────────────────────┐    │
 * │  │  <description text area>                 │    │
 * │  └──────────────────────────────────────────┘    │
 * │  Project name: [________________]                │
 * │  Save location: [path____________] [Browse…]     │
 * │                        [Cancel] [Generate ▶]     │
 * └──────────────────────────────────────────────────┘
 */
public class GenerateProjectDialog extends BaseAIDialog {

    private JTextArea  descriptionArea;
    private JTextField projectNameField;
    private JTextField saveLocationField;

    private final BlueJ blueJ;

    public GenerateProjectDialog(Frame owner, BlueJ blueJ) {
        super(owner, "AI Assistant – Generate Project");
        this.blueJ = blueJ;
        setSize(740, 540);
    }

    @Override protected String getInstruction()    { return "Describe the project you want to build:"; }
    @Override protected String getActionLabel()    { return "Generate ▶"; }
    @Override protected String getLoadingMessage() { return "Generating your project files…"; }
    @Override protected String getResultTitle()    { return "Generated Project"; }

    @Override
    protected JPanel buildInputPanel() {
        // ---- Description area -----------------------------------------------
        descriptionArea = new JTextArea(6, 0);
        descriptionArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        String placeholder = "e.g. A simple student grade tracker with a Student class, "
                           + "a Course class, and a GradeBook class that stores students "
                           + "and calculates averages. Include a Main class to demonstrate it.";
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

        // ---- Project name ---------------------------------------------------
        projectNameField = new JTextField("MyProject");
        JLabel nameLabel = new JLabel("Project name:");
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 12f));

        // ---- Save location --------------------------------------------------
        String desktop = System.getProperty("user.home") + File.separator + "Desktop";
        saveLocationField = new JTextField(desktop);
        saveLocationField.setFont(saveLocationField.getFont().deriveFont(Font.PLAIN, 12f));

        JButton browseButton = new JButton("Browse…");
        browseButton.setFont(browseButton.getFont().deriveFont(Font.PLAIN, 12f));
        browseButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(saveLocationField.getText());
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                saveLocationField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JLabel locationLabel = new JLabel("Save location:");
        locationLabel.setFont(locationLabel.getFont().deriveFont(Font.PLAIN, 12f));

        // ---- Options panel --------------------------------------------------
        JPanel optionsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(5, 0, 3, 8);
        gc.anchor  = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        optionsPanel.add(nameLabel, gc);
        gc.gridx = 1; gc.gridwidth = 2; gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;
        optionsPanel.add(projectNameField, gc);

        gc.gridx = 0; gc.gridy = 1; gc.gridwidth = 1; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        optionsPanel.add(locationLabel, gc);
        gc.gridx = 1; gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;
        optionsPanel.add(saveLocationField, gc);
        gc.gridx = 2; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        optionsPanel.add(browseButton, gc);

        // ---- Assemble -------------------------------------------------------
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill    = GridBagConstraints.BOTH;
        c.weightx = 1.0;
        c.gridx   = 0;
        c.insets  = new Insets(0, 0, 4, 0);

        c.gridy = 0; c.weighty = 1.0; panel.add(descScroll,    c);
        c.gridy = 1; c.weighty = 0.0; panel.add(optionsPanel,  c);

        return panel;
    }

    @Override
    protected String getInputCode() {
        String desc = descriptionArea.getText().trim();
        String placeholder = "e.g. A simple student grade tracker with a Student class, "
                           + "a Course class, and a GradeBook class that stores students "
                           + "and calculates averages. Include a Main class to demonstrate it.";
        if (desc.isEmpty() || desc.equals(placeholder)) {
            JOptionPane.showMessageDialog(this,
                "Please describe the project before generating.",
                "No Description Provided",
                JOptionPane.WARNING_MESSAGE);
            return null;
        }

        String projectName = projectNameField.getText().trim();
        if (projectName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a project name.",
                "No Project Name",
                JOptionPane.WARNING_MESSAGE);
            return null;
        }

        String saveLocation = saveLocationField.getText().trim();
        if (saveLocation.isEmpty() || !new File(saveLocation).isDirectory()) {
            JOptionPane.showMessageDialog(this,
                "Please choose a valid save location.",
                "Invalid Location",
                JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return desc;
    }

    @Override
    protected String buildPrompt(String description) {
        return "Generate a complete multi-class Java project for a student.\n\n"
             + "Description: " + description + "\n\n"
             + "Requirements:\n"
             + "1. Generate ALL necessary .java files\n"
             + "2. Each file MUST start with exactly this delimiter on its own line:\n"
             + "   ### FILE: ClassName.java ###\n"
             + "   followed immediately by the Java source code\n"
             + "3. No markdown fences (no ``` blocks)\n"
             + "4. No explanations between files — only the delimiter then code\n"
             + "5. All classes must compile with Java 17\n"
             + "6. Add Javadoc comments to every class and public method\n"
             + "7. Include a Main.java that demonstrates all the classes\n\n"
             + "Example format:\n"
             + "### FILE: Animal.java ###\n"
             + "public class Animal {\n"
             + "    ...\n"
             + "}\n"
             + "### FILE: Main.java ###\n"
             + "public class Main {\n"
             + "    ...\n"
             + "}\n";
    }

    /**
     * Parse the AI response into individual files, write them to a new
     * project folder, then open the project in BlueJ.
     */
    @Override
    protected void onResult(String result) {
        String projectName  = projectNameField.getText().trim();
        File   saveLocation = new File(saveLocationField.getText().trim());
        File   projectDir   = new File(saveLocation, projectName);

        Map<String, String> files = parseFiles(result);

        if (files.isEmpty()) {
            // AI didn't follow the format — fall back to showing the raw output
            dispose();
            new ResultDialog(null, getResultTitle(), result).setVisible(true);
            JOptionPane.showMessageDialog(null,
                "Could not parse individual files from the AI response.\n"
              + "The raw output is shown below — copy the classes manually.",
                "Parse Warning",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!projectDir.exists()) projectDir.mkdirs();

            for (Map.Entry<String, String> entry : files.entrySet()) {
                File javaFile = new File(projectDir, entry.getKey());
                Files.writeString(javaFile.toPath(), entry.getValue().trim());
            }

            // Try to open in BlueJ; fall back to showing the path
            boolean opened = false;
            if (blueJ != null) {
                try {
                    blueJ.openProject(projectDir.getAbsolutePath());
                    opened = true;
                } catch (Exception ignored) {}
            }

            dispose();

            String message = files.size() + " file(s) written to:\n" + projectDir.getAbsolutePath()
                           + (opened ? "\n\nThe project has been opened in BlueJ."
                                     : "\n\nOpen it in BlueJ via: Project → Open Project");
            JOptionPane.showMessageDialog(null, message, "Project Generated", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            dispose();
            new ResultDialog(null, getResultTitle(), result).setVisible(true);
            JOptionPane.showMessageDialog(null,
                "Could not write project files:\n" + ex.getMessage(),
                "Write Failed",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Split the AI response into a filename → source map using the
     * "### FILE: ClassName.java ###" delimiter.
     */
    private static Map<String, String> parseFiles(String response) {
        Map<String, String> files = new LinkedHashMap<>();
        Pattern delimiter = Pattern.compile("###\\s*FILE:\\s*(\\S+\\.java)\\s*###");
        Matcher matcher   = delimiter.matcher(response);

        // Collect all match positions first
        java.util.List<String> names  = new java.util.ArrayList<>();
        java.util.List<Integer> ends  = new java.util.ArrayList<>();

        while (matcher.find()) {
            names.add(matcher.group(1));
            ends.add(matcher.end());
        }

        for (int i = 0; i < names.size(); i++) {
            int contentStart = ends.get(i);
            int contentEnd   = (i + 1 < ends.size())
                ? response.lastIndexOf("### FILE:", ends.get(i + 1) - 1)
                : response.length();

            // Simpler: find next "### FILE:" after contentStart
            int nextDelim = response.indexOf("### FILE:", contentStart);
            contentEnd    = (nextDelim != -1) ? nextDelim : response.length();

            String code = response.substring(contentStart, contentEnd).trim();
            code = code.replaceAll("(?s)^```(?:java)?\\s*", "").replaceAll("(?s)```\\s*$", "").trim();
            files.put(names.get(i), code);
        }

        return files;
    }
}
