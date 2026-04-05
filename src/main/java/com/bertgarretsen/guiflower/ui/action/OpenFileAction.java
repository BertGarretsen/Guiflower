package com.bertgarretsen.guiflower.ui.action;

import com.bertgarretsen.guiflower.ui.MainFrame;
import com.formdev.flatlaf.util.SystemFileChooser;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class OpenFileAction extends AbstractAction {
    private final MainFrame mainFrame;

    public OpenFileAction(MainFrame mainFrame) {
        super("Open...");
        this.mainFrame = mainFrame;
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_O, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        SystemFileChooser chooser = new SystemFileChooser();
        chooser.addChoosableFileFilter(
                new SystemFileChooser.FileNameExtensionFilter(
                        "Java Archives (*.jar, *.class)", "jar", "class"));
        if (chooser.showOpenDialog(mainFrame) == SystemFileChooser.APPROVE_OPTION) {
            mainFrame.openProject(chooser.getSelectedFile());
        }
    }
}
