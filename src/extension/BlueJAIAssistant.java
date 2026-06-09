package extension;

import bluej.extensions2.BPackage;
import bluej.extensions2.BlueJ;
import bluej.extensions2.Extension;
import bluej.extensions2.MenuGenerator;
import extension.ui.ExplainDialog;
import extension.ui.GenerateMethodDialog;
import extension.ui.GenerateJavaDocDialog;
import extension.ui.GenerateClassDialog;
import extension.ui.GenerateProjectDialog;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javax.swing.SwingUtilities;

public class BlueJAIAssistant extends Extension {

    private static final String EXTENSION_NAME    = "BlueJ AI Assistant";
    private static final String EXTENSION_VERSION = "2.1.0";

    private BlueJ blueJ;

    @Override
    public void startup(BlueJ blueJ) {
        this.blueJ = blueJ;
        blueJ.setMenuGenerator(new AIMenuGenerator());
    }

    @Override public void terminate() {}

    @Override public boolean isCompatible() { return true; }
    @Override public String  getVersion()   { return EXTENSION_VERSION; }
    @Override public String  getName()      { return EXTENSION_NAME; }

    private class AIMenuGenerator extends MenuGenerator {

        @Override
        public MenuItem getToolsMenuItem(BPackage context) {

            Menu aiMenu = new Menu("AI Assistant");

            MenuItem explainItem = new MenuItem("Explain Code");
            explainItem.setOnAction(e ->
                SwingUtilities.invokeLater(() -> new ExplainDialog(null).setVisible(true))
            );

            MenuItem generateMethodItem = new MenuItem("Generate Method");
            generateMethodItem.setOnAction(e ->
                SwingUtilities.invokeLater(() -> new GenerateMethodDialog(null).setVisible(true))
            );

            MenuItem generateJavaDocItem = new MenuItem("Generate JavaDoc");
            generateJavaDocItem.setOnAction(e ->
                SwingUtilities.invokeLater(() -> new GenerateJavaDocDialog(null).setVisible(true))
            );

            MenuItem generateClassItem = new MenuItem("Generate Class");
            generateClassItem.setOnAction(e ->
                SwingUtilities.invokeLater(() -> new GenerateClassDialog(null, context).setVisible(true))
            );

            MenuItem generateProjectItem = new MenuItem("Generate Project");
            generateProjectItem.setOnAction(e ->
                SwingUtilities.invokeLater(() -> new GenerateProjectDialog(null, blueJ).setVisible(true))
            );

            aiMenu.getItems().addAll(
                explainItem,
                generateMethodItem,
                generateJavaDocItem,
                new SeparatorMenuItem(),
                generateClassItem,
                generateProjectItem
            );

            return aiMenu;
        }
    }
}
