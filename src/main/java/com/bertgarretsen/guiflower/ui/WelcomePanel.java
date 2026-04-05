package com.bertgarretsen.guiflower.ui;

import com.bertgarretsen.guiflower.model.RecentFiles;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;

public class WelcomePanel extends JPanel {
    private final Runnable onOpen;
    private final Consumer<File> onOpenFile;
    private final RecentFiles recentFiles;

    public WelcomePanel(Runnable onOpen, Consumer<File> onOpenFile, RecentFiles recentFiles) {
        this.onOpen = onOpen;
        this.onOpenFile = onOpenFile;
        this.recentFiles = recentFiles;
        setLayout(new GridBagLayout()); // centres the inner panel both axes
        buildContent();
    }

    private void buildContent() {
        removeAll();

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);

        JLabel title = new JLabel("Guiflower");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 36f));
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Java Decompiler powered by Vineflower");
        subtitle.setForeground(UIManager.getColor("Label.disabledForeground"));
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JButton openButton = new JButton("Open JAR File…");
        openButton.setAlignmentX(CENTER_ALIGNMENT);
        openButton.setMaximumSize(new Dimension(220, 38));
        openButton.setPreferredSize(new Dimension(220, 38));
        openButton.setFont(openButton.getFont().deriveFont(Font.PLAIN, 14f));
        openButton.addActionListener(e -> onOpen.run());

        JLabel tip = new JLabel("<html><center>Tip: press <b>Ctrl+F</b> to search within a class,<br>"
                + "<b>Ctrl+Shift+F</b> to search across all classes.</center></html>");
        tip.setForeground(UIManager.getColor("Label.disabledForeground"));
        tip.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(title);
        inner.add(Box.createVerticalStrut(4));
        inner.add(subtitle);
        inner.add(Box.createVerticalStrut(28));
        inner.add(openButton);
        inner.add(Box.createVerticalStrut(20));
        inner.add(tip);

        // Recent files section
        JPanel recentSection = buildRecentSection();
        if (recentSection != null) {
            inner.add(Box.createVerticalStrut(28));
            inner.add(recentSection);
        }

        add(inner);
        revalidate();
        repaint();
    }

    private JPanel buildRecentSection() {
        List<File> files = recentFiles.getAll();
        if (files.isEmpty()) return null;

        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setOpaque(false);

        JLabel header = new JLabel("— Recent Files —");
        header.setForeground(UIManager.getColor("Label.disabledForeground"));
        header.setAlignmentX(CENTER_ALIGNMENT);
        section.add(header);
        section.add(Box.createVerticalStrut(8));

        for (File f : files) {
            JButton btn = new JButton(f.getName());
            btn.setAlignmentX(CENTER_ALIGNMENT);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setToolTipText(f.getAbsolutePath());
            btn.setFont(btn.getFont().deriveFont(Font.PLAIN, 13f));

            if (f.exists()) {
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                btn.setForeground(UIManager.getColor("Component.linkColor") != null
                        ? UIManager.getColor("Component.linkColor")
                        : new Color(100, 160, 230));
                btn.addActionListener(e -> onOpenFile.accept(f));
                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        btn.setText("<html><u>" + f.getName() + "</u></html>");
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        btn.setText(f.getName());
                    }
                });
            } else {
                btn.setEnabled(false);
                btn.setForeground(UIManager.getColor("Label.disabledForeground"));
            }

            section.add(btn);
            section.add(Box.createVerticalStrut(2));
        }

        return section;
    }

    /**
     * Call when the welcome panel becomes visible again to refresh the recent files list.
     */
    public void refresh() {
        buildContent();
    }
}
