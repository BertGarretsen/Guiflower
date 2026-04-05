package com.bertgarretsen.guiflower.ui;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rsyntaxtextarea.Theme;
import org.fife.ui.rtextarea.RTextScrollPane;

import javax.swing.*;
import javax.swing.text.Utilities;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.InputStream;
import java.util.function.Consumer;

public class CodePanel extends JPanel {
    private final RSyntaxTextArea textArea;
    private final SearchBar searchBar;
    private Consumer<String> onFindUsages;

    public CodePanel() {
        setLayout(new BorderLayout());
        textArea = new RSyntaxTextArea();
        textArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JAVA);
        textArea.setCodeFoldingEnabled(true);
        textArea.setEditable(false);
        textArea.setAntiAliasingEnabled(true);
        textArea.setMarkOccurrences(true);

        try (InputStream in = getClass().getResourceAsStream("/org/fife/ui/rsyntaxtextarea/themes/dark.xml")) {
            if (in != null) {
                Theme.load(in).apply(textArea);
            }
        } catch (Exception ignored) {
        }

        searchBar = new SearchBar(textArea);

        textArea.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_F, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()),
                "showSearch");
        textArea.getActionMap().put("showSearch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchBar.open();
            }
        });

        textArea.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_F7, ActionEvent.ALT_MASK), "findUsages");
        textArea.getActionMap().put("findUsages", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                triggerFindUsages();
            }
        });

        JMenuItem findUsagesItem = new JMenuItem("Find Usages");
        findUsagesItem.addActionListener(e -> triggerFindUsages());
        JPopupMenu popup = textArea.getPopupMenu();
        if (popup != null) {
            popup.addSeparator();
            popup.add(findUsagesItem);
        }

        displayPlaceholder();
        add(new RTextScrollPane(textArea), BorderLayout.CENTER);
        add(searchBar, BorderLayout.SOUTH);
    }

    public void setOnFindUsages(Consumer<String> callback) {
        this.onFindUsages = callback;
    }

    private void triggerFindUsages() {
        String id = getIdentifierAtCaret();
        if (!id.isBlank() && onFindUsages != null) onFindUsages.accept(id);
    }

    private String getIdentifierAtCaret() {
        String sel = textArea.getSelectedText();
        if (sel != null && !sel.isBlank()) return sel.strip();
        try {
            int pos = textArea.getCaretPosition();
            int start = Utilities.getWordStart(textArea, pos);
            int end = Utilities.getWordEnd(textArea, pos);
            return textArea.getText(start, end - start).strip();
        } catch (Exception ex) {
            return "";
        }
    }

    public void displaySource(String source) {
        textArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JAVA);
        textArea.setText(source);
        textArea.setCaretPosition(0);
        searchBar.reset();
    }

    public void scrollToLine(int lineNumber) {
        if (lineNumber <= 0) return;
        SwingUtilities.invokeLater(() -> {
            try {
                int lineIndex = Math.min(lineNumber - 1, textArea.getLineCount() - 1);
                int offset = textArea.getLineStartOffset(lineIndex);
                textArea.setCaretPosition(offset);
                java.awt.geom.Rectangle2D rect = textArea.modelToView2D(offset);
                if (rect != null) textArea.scrollRectToVisible(rect.getBounds());
            } catch (Exception ignored) {
            }
        });
    }

    public void displayError(String message) {
        textArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
        textArea.setText(message);
        textArea.setCaretPosition(0);
        searchBar.reset();
    }

    public void displayPlaceholder() {
        textArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
        textArea.setText("// Select a class to decompile...");
        searchBar.reset();
    }
}
