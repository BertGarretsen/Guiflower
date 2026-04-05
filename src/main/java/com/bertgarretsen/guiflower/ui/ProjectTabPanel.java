package com.bertgarretsen.guiflower.ui;

import com.bertgarretsen.guiflower.model.ClassEntry;
import com.bertgarretsen.guiflower.model.DecompiledClass;
import com.bertgarretsen.guiflower.model.OpenProject;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class ProjectTabPanel extends JPanel {
    private final OpenProject project;
    private final ClassTreePanel treePanel;
    private final CodePanel codePanel;
    private final StatusBar statusBar;
    private final ProjectSearchPanel searchPanel;
    private SwingWorker<DecompiledClass, Void> activeWorker;

    public ProjectTabPanel(OpenProject project, StatusBar statusBar) {
        this.project = project;
        this.statusBar = statusBar;
        setLayout(new BorderLayout());

        treePanel = new ClassTreePanel(project.getRootEntry());
        codePanel = new CodePanel();
        searchPanel = new ProjectSearchPanel(project, this::selectClass);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treePanel, codePanel);
        splitPane.setDividerLocation(220);
        splitPane.setOneTouchExpandable(true);
        add(splitPane, BorderLayout.CENTER);
        add(searchPanel, BorderLayout.SOUTH);

        treePanel.setOnClassSelected(this::onClassSelected);
        codePanel.setOnFindUsages(identifier -> searchPanel.openWithQuery(identifier));

        // Ctrl+Shift+F opens project-wide search
        int modifiers = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx() | KeyEvent.SHIFT_DOWN_MASK;
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, modifiers), "showProjectSearch");
        getActionMap().put("showProjectSearch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchPanel.open();
            }
        });
    }

    private void onClassSelected(ClassEntry entry) {
        selectClass(entry, -1);
    }

    public void selectClass(ClassEntry entry, int lineNumber) {
        if (activeWorker != null && !activeWorker.isDone()) {
            activeWorker.cancel(true);
        }
        statusBar.setStatus("Decompiling " + entry.getName() + "… (first open decompiles entire JAR)");

        activeWorker = new SwingWorker<>() {
            @Override
            protected DecompiledClass doInBackground() {
                return project.getOrDecompile(entry);
            }

            @Override
            protected void done() {
                try {
                    DecompiledClass result = get();
                    if (result.isError()) {
                        codePanel.displayError(result.sourceCode());
                    } else {
                        codePanel.displaySource(result.sourceCode());
                        codePanel.scrollToLine(lineNumber);
                    }
                    statusBar.setStatus("Ready");
                } catch (Exception e) {
                    if (!isCancelled()) {
                        codePanel.displayError("// Error: " + e.getMessage());
                        statusBar.setStatus("Error");
                    }
                }
            }
        };
        activeWorker.execute();
    }

    public OpenProject getProject() {
        return project;
    }
}
