package com.bertgarretsen.guiflower.ui;


import com.bertgarretsen.guiflower.model.ClassEntry;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.util.function.Consumer;

public class ClassTreePanel extends JPanel {
    private final JTree tree;
    private Consumer<ClassEntry> onClassSelected;

    public ClassTreePanel(ClassEntry root) {
        setLayout(new BorderLayout());
        DefaultMutableTreeNode treeRoot = new DefaultMutableTreeNode(root);
        for (ClassEntry child : root.getChildren()) {
            treeRoot.add(buildTreeNode(child));
        }
        tree = new JTree(new DefaultTreeModel(treeRoot));
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);

        tree.addTreeSelectionListener(e -> {
            if (onClassSelected == null) return;
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
            if (node == null) return;
            Object userObj = node.getUserObject();
            if (userObj instanceof ClassEntry ce && !ce.isPackage()) {
                onClassSelected.accept(ce);
            }
        });

        add(new JScrollPane(tree), BorderLayout.CENTER);
    }

    private DefaultMutableTreeNode buildTreeNode(ClassEntry entry) {
        ClassEntry display = flatten(entry);
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(display);
        for (ClassEntry child : display.getChildren()) {
            node.add(buildTreeNode(child));
        }
        return node;
    }

    private ClassEntry flatten(ClassEntry entry) {
        if (!entry.isPackage()) return entry;

        ClassEntry current = entry;
        StringBuilder name = new StringBuilder(entry.getName());

        while (current.getChildren().size() == 1 && current.getChildren().getFirst().isPackage()) {
            current = current.getChildren().getFirst();
            name.append('.').append(current.getName());
        }

        if (current == entry) return entry;

        ClassEntry merged = new ClassEntry(name.toString(), current.getQualifiedName(), true);
        for (ClassEntry child : current.getChildren()) {
            merged.addChild(child);
        }
        return merged;
    }

    public void setOnClassSelected(Consumer<ClassEntry> callback) {
        this.onClassSelected = callback;
    }
}
