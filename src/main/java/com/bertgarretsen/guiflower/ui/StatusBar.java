package com.bertgarretsen.guiflower.ui;

import javax.swing.*;
import java.awt.*;

public class StatusBar extends JPanel {
    private final JLabel label = new JLabel("Ready");

    public StatusBar() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        add(label, BorderLayout.WEST);
    }

    public void setStatus(String message) {
        label.setText(message);
    }
}
