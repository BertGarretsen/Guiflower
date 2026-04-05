package com.bertgarretsen.guiflower.ui;

import com.bertgarretsen.guiflower.model.OpenProject;
import com.bertgarretsen.guiflower.model.RecentFiles;
import com.bertgarretsen.guiflower.ui.action.CloseTabAction;
import com.bertgarretsen.guiflower.ui.action.OpenFileAction;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {
    private final JTabbedPane tabbedPane = new JTabbedPane();
    private final StatusBar statusBar = new StatusBar();
    private final RecentFiles recentFiles = new RecentFiles();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final WelcomePanel welcomePanel;
    private JMenu recentMenu;

    public MainFrame() {
        super("Guiflower - Java Decompiler");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        welcomePanel = new WelcomePanel(() -> new OpenFileAction(this).actionPerformed(null), this::openProject, recentFiles);
        cardPanel.add(welcomePanel, "welcome");
        cardPanel.add(tabbedPane, "tabs");
        cards.show(cardPanel, "welcome");

        add(cardPanel, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');
        fileMenu.add(new OpenFileAction(this));
        recentMenu = new JMenu("Open Recent");
        fileMenu.add(recentMenu);
        refreshRecentMenu();
        fileMenu.add(new CloseTabAction(this));
        fileMenu.addSeparator();
        fileMenu.add(new AbstractAction("Exit") {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        menuBar.add(fileMenu);
        return menuBar;
    }

    private void refreshRecentMenu() {
        recentMenu.removeAll();
        List<File> files = recentFiles.getAll();
        if (files.isEmpty()) {
            JMenuItem empty = new JMenuItem("No recent files");
            empty.setEnabled(false);
            recentMenu.add(empty);
            return;
        }
        for (File f : files) {
            JMenuItem item = new JMenuItem(f.getName());
            item.setToolTipText(f.getAbsolutePath());
            item.setEnabled(f.exists());
            item.addActionListener(e -> openProject(f));
            recentMenu.add(item);
        }
        recentMenu.addSeparator();
        recentMenu.add(new AbstractAction("Clear Recent Files") {
            @Override
            public void actionPerformed(ActionEvent e) {
                recentFiles.clear();
                refreshRecentMenu();
            }
        });
    }

    public void openProject(File file) {
        try {
            OpenProject project = new OpenProject(file);
            ProjectTabPanel tabPanel = new ProjectTabPanel(project, statusBar);
            tabbedPane.addTab(project.getDisplayName(), tabPanel);
            tabbedPane.setSelectedComponent(tabPanel);
            recentFiles.add(file);
            refreshRecentMenu();
            cards.show(cardPanel, "tabs");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to open file:\n" + e.getMessage(), "Open Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void closeActiveTab() {
        int idx = tabbedPane.getSelectedIndex();
        if (idx < 0) return;
        Component comp = tabbedPane.getComponentAt(idx);
        tabbedPane.removeTabAt(idx);
        if (comp instanceof ProjectTabPanel panel) {
            try {
                panel.getProject().close();
            } catch (IOException ignored) {
            }
        }
        if (tabbedPane.getTabCount() == 0) {
            welcomePanel.refresh();
            cards.show(cardPanel, "welcome");
        }
    }
}
