package extension.ui;

import extension.ai.OpenRouterClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.concurrent.ExecutionException;

/**
 * BaseAIDialog – Abstract base class shared by all three feature dialogs.
 *
 * Encapsulates the repeating skeleton:
 *   ┌─────────────────────────────────────────┐
 *   │  [title]                                │
 *   │  [instructionLabel]                     │
 *   │  [buildInputPanel()]   ← subclass fills │
 *   │  [optional: extra south panel]          │
 *   │              [Cancel]  [actionButton]   │
 *   └─────────────────────────────────────────┘
 *
 * Subclasses must implement:
 *   {@link #getInstruction()}   – label text above the input area
 *   {@link #getActionLabel()}   – text on the primary action button (e.g. "Explain ▶")
 *   {@link #getLoadingMessage()} – text shown in the spinner dialog
 *   {@link #buildInputPanel()}  – the centre panel (code area, text fields, etc.)
 *   {@link #getInputCode()}     – the Java code / description the user typed
 *   {@link #buildPrompt(String)} – constructs the prompt sent to the AI
 *   {@link #getResultTitle()}   – window title of the result dialog
 *
 * All HTTP work runs on a {@link SwingWorker} background thread so the EDT
 * (and therefore the loading spinner) stays fully responsive.
 */
public abstract class BaseAIDialog extends JDialog {

    // -------------------------------------------------------------------------
    // Shared UI state
    // -------------------------------------------------------------------------

    /** Primary action button – label and enabled-state managed by this class. */
    protected JButton actionButton;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Build and configure the common dialog skeleton.
     *
     * @param owner     parent frame (may be null)
     * @param title     window title bar text
     */
    protected BaseAIDialog(Frame owner, String title) {
        super(owner, title, true /* modal */);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setMinimumSize(new Dimension(520, 370));
        setLocationRelativeTo(owner);

        // ---- Instruction label ---------------------------------------------
        JLabel instructionLabel = new JLabel(getInstruction());
        instructionLabel.setFont(instructionLabel.getFont().deriveFont(Font.BOLD, 13f));

        // ---- Centre panel (subclass-defined) --------------------------------
        JPanel inputPanel = buildInputPanel();

        // ---- Buttons -------------------------------------------------------
        actionButton = new JButton(getActionLabel());
        actionButton.setBackground(new Color(0, 120, 215));
        actionButton.setForeground(Color.WHITE);
        actionButton.setFocusPainted(false);
        actionButton.setFont(actionButton.getFont().deriveFont(Font.BOLD));
        actionButton.addActionListener(e -> onActionClicked());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.add(cancelButton);
        buttonPanel.add(actionButton);

        // ---- Assemble ------------------------------------------------------
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(new EmptyBorder(16, 16, 12, 16));
        content.add(instructionLabel, BorderLayout.NORTH);
        content.add(inputPanel,       BorderLayout.CENTER);
        content.add(buttonPanel,      BorderLayout.SOUTH);

        setContentPane(content);
    }

    // -------------------------------------------------------------------------
    // Abstract contract
    // -------------------------------------------------------------------------

    /** @return text shown in the bold label above the input area */
    protected abstract String getInstruction();

    /** @return label on the primary action button */
    protected abstract String getActionLabel();

    /** @return message shown inside the loading spinner dialog */
    protected abstract String getLoadingMessage();

    /** @return the centre panel containing text areas / fields */
    protected abstract JPanel buildInputPanel();

    /**
     * Collect and validate the user's input.
     *
     * @return the Java code or description entered by the user,
     *         or {@code null} if validation fails (subclass already showed a warning)
     */
    protected abstract String getInputCode();

    /**
     * Build the prompt that will be sent to OpenRouter.
     *
     * @param userInput the text returned by {@link #getInputCode()}
     * @return the full prompt string
     */
    protected abstract String buildPrompt(String userInput);

    /** @return title displayed in the {@link ResultDialog} window */
    protected abstract String getResultTitle();

    // -------------------------------------------------------------------------
    // Shared action handler
    // -------------------------------------------------------------------------

    /**
     * Called when the user clicks the action button.
     * Validates input, then runs the API call on a background worker thread
     * while showing a blocking loading dialog on the EDT.
     */
    private void onActionClicked() {
        String userInput = getInputCode();
        if (userInput == null) return; // subclass already showed a warning

        // Lock the button against double-clicks.
        actionButton.setEnabled(false);
        actionButton.setText("Working…");

        LoadingDialog loadingDialog = new LoadingDialog(this, getLoadingMessage());

        SwingWorker<String, Void> worker = new SwingWorker<>() {

            @Override
            protected String doInBackground() throws Exception {
                SwingUtilities.invokeLater(() -> loadingDialog.setVisible(true));
                String prompt = buildPrompt(userInput);
                OpenRouterClient client = new OpenRouterClient();
                return client.sendPrompt(prompt);
            }

            @Override
            protected void done() {
                loadingDialog.setVisible(false);
                loadingDialog.dispose();
                actionButton.setEnabled(true);
                actionButton.setText(getActionLabel());

                try {
                    String result = get();
                    onResult(result);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    showError(cause != null ? cause.getMessage() : ex.getMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Request was interrupted. Please try again.");
                }
            }
        };

        worker.execute();
    }

    // -------------------------------------------------------------------------
    // Shared helpers
    // -------------------------------------------------------------------------

    /**
     * Called on the EDT when the AI returns a result.
     * Default behaviour: close this dialog and open ResultDialog.
     * Subclasses may override to do something else (e.g. write a file).
     */
    protected void onResult(String result) {
        dispose();
        ResultDialog rd = new ResultDialog(null, getResultTitle(), result);
        rd.setVisible(true);
        rd.toFront();
        rd.requestFocus();
    }

    /**
     * Display a standard error dialog.
     *
     * @param message human-readable error description
     */
    protected void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            "Error calling OpenRouter API:\n\n" + message,
            "AI Assistant Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Convenience: build a scroll-wrapped monospaced JTextArea with a grey
     * placeholder that disappears on first focus.
     *
     * @param placeholder placeholder text shown before the user types
     * @return a two-element array: [JTextArea, JScrollPane]
     */
    protected Object[] buildCodeArea(String placeholder) {
        JTextArea area = new JTextArea();
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setTabSize(4);
        area.setLineWrap(false);
        area.setText(placeholder);
        area.setForeground(Color.GRAY);

        area.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (area.getText().equals(placeholder)) {
                    area.setText("");
                    area.setForeground(UIManager.getColor("TextArea.foreground"));
                }
            }
        });

        JScrollPane scroll = new JScrollPane(area);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        return new Object[]{ area, scroll };
    }

    // =========================================================================
    // Inner class: LoadingDialog
    // =========================================================================

    /**
     * Non-closeable modal spinner shown while the HTTP request is in flight.
     */
    static class LoadingDialog extends JDialog {

        LoadingDialog(Dialog owner, String message) {
            super(owner, "Please wait…", true);

            setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
            setSize(300, 115);
            setResizable(false);
            setLocationRelativeTo(owner);

            JLabel label = new JLabel(message, SwingConstants.CENTER);
            label.setBorder(new EmptyBorder(20, 20, 10, 20));

            JProgressBar bar = new JProgressBar();
            bar.setIndeterminate(true);
            bar.setBorder(new EmptyBorder(0, 20, 20, 20));

            JPanel panel = new JPanel(new BorderLayout());
            panel.add(label, BorderLayout.CENTER);
            panel.add(bar,   BorderLayout.SOUTH);
            setContentPane(panel);
        }
    }
}
