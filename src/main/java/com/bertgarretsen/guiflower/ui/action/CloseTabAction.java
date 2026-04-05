package com.bertgarretsen.guiflower.ui.action;

import com.bertgarretsen.guiflower.ui.MainFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class CloseTabAction extends AbstractAction {
    private final MainFrame mainFrame;

    public CloseTabAction(MainFrame mainFrame) {
        super("Close Tab");
        this.mainFrame = mainFrame;
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_W,
                java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        mainFrame.closeActiveTab();
    }
}
