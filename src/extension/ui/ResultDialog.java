package extension.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

/**
 * ResultDialog – Scrollable, non-modal dialog for displaying AI output.
 *
 * Shared by all three features (Explain Code, Generate Method, Generate JavaDoc).
 * The window title and result text are supplied at construction time so the same
 * class serves every use-case without subclassing.
 *
 * Layout:
 * ┌──────────────────────────────────────────────────┐
 * │  [title]                                         │
 * │  ┌────────────────────────────────────────────┐  │
 * │  │  <scrollable, word-wrapped, read-only area> │  │
 * │  └────────────────────────────────────────────┘  │
 * │                   [Copy to Clipboard]  [Close]   │
 * └──────────────────────────────────────────────────┘
 */
public class ResultDialog extends JDialog {

    /**
     * @param owner       parent frame – may be null
     * @param windowTitle title shown in the dialog's title bar
     * @param resultText  the plain-text content returned by the AI
     */
    public ResultDialog(Frame owner, String windowTitle, String resultText) {
        super(owner, windowTitle, false /* non-modal: user can read alongside BlueJ */);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 580);
        setMinimumSize(new Dimension(520, 380));
        setLocationRelativeTo(owner);

        // ---- Result text area ----------------------------------------------
        JTextArea resultArea = new JTextArea(resultText);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        resultArea.setBackground(new Color(250, 250, 252));
        resultArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        resultArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // ---- Buttons -------------------------------------------------------
        JButton copyButton  = new JButton("Copy to Clipboard");
        JButton closeButton = new JButton("Close");

        copyButton.addActionListener(e -> {
            Toolkit.getDefaultToolkit()
                   .getSystemClipboard()
                   .setContents(new StringSelection(resultArea.getText()), null);
            copyButton.setText("Copied ✓");
            Timer reset = new Timer(2000, ev -> copyButton.setText("Copy to Clipboard"));
            reset.setRepeats(false);
            reset.start();
        });

        closeButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(closeButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.add(copyButton);
        buttonPanel.add(closeButton);

        // ---- Layout --------------------------------------------------------
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(new EmptyBorder(16, 16, 12, 16));
        content.add(scrollPane,   BorderLayout.CENTER);
        content.add(buttonPanel,  BorderLayout.SOUTH);

        setContentPane(content);
    }
}
