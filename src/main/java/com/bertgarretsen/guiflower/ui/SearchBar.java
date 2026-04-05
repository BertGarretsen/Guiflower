package com.bertgarretsen.guiflower.ui;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.SearchContext;
import org.fife.ui.rtextarea.SearchEngine;
import org.fife.ui.rtextarea.SearchResult;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class SearchBar extends JPanel {
    private final RSyntaxTextArea textArea;
    private final SearchContext context = new SearchContext();

    private final JTextField searchField = new JTextField(20);
    private final JLabel matchLabel = new JLabel();
    private final JCheckBox matchCase = new JCheckBox("Match case");
    private final JCheckBox wholeWord = new JCheckBox("Whole word");
    private final JCheckBox regex = new JCheckBox("Regex");

    public SearchBar(RSyntaxTextArea textArea) {
        this.textArea = textArea;
        setLayout(new FlowLayout(FlowLayout.LEFT, 6, 4));
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                UIManager.getColor("Separator.foreground")));

        JButton closeButton = new JButton("✕");
        closeButton.setMargin(new Insets(1, 4, 1, 4));
        closeButton.setFocusable(false);
        closeButton.addActionListener(e -> close());

        JButton prevButton = new JButton("‹");
        prevButton.setMargin(new Insets(1, 6, 1, 6));
        prevButton.setFocusable(false);
        prevButton.setToolTipText("Previous match (Shift+Enter)");
        prevButton.addActionListener(e -> findPrev());

        JButton nextButton = new JButton("›");
        nextButton.setMargin(new Insets(1, 6, 1, 6));
        nextButton.setFocusable(false);
        nextButton.setToolTipText("Next match (Enter)");
        nextButton.addActionListener(e -> findNext());

        add(closeButton);
        add(new JLabel("Find:"));
        add(searchField);
        add(prevButton);
        add(nextButton);
        add(matchLabel);
        add(matchCase);
        add(wholeWord);
        add(regex);

        // Live update on text change
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateSearch();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateSearch();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateSearch();
            }
        });

        searchField.addActionListener(e -> findNext());
        searchField.getInputMap().put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, KeyEvent.SHIFT_DOWN_MASK), "findPrev");
        searchField.getActionMap().put("findPrev", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                findPrev();
            }
        });

        searchField.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "hide");
        searchField.getActionMap().put("hide", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                close();
            }
        });

        for (JCheckBox cb : new JCheckBox[]{matchCase, wholeWord, regex}) {
            cb.setFocusable(false);
            cb.addActionListener(e -> updateSearch());
        }

        setVisible(false);
        context.setSearchWrap(true);
    }

    public void open() {
        setVisible(true);
        searchField.requestFocusInWindow();
        searchField.selectAll();
    }

    public void close() {
        setVisible(false);
        context.setSearchFor("");
        SearchEngine.markAll(textArea, context);
        textArea.requestFocusInWindow();
    }

    public void reset() {
        searchField.setText("");
        close();
    }

    private void findNext() {
        context.setSearchForward(true);
        SearchEngine.find(textArea, context);
    }

    private void findPrev() {
        context.setSearchForward(false);
        SearchEngine.find(textArea, context);
    }

    private void updateSearch() {
        String query = searchField.getText();
        context.setSearchFor(query);
        context.setMatchCase(matchCase.isSelected());
        context.setWholeWord(wholeWord.isSelected());
        context.setRegularExpression(regex.isSelected());
        context.setMarkAll(true);

        if (query.isEmpty()) {
            matchLabel.setText("");
            SearchEngine.markAll(textArea, context);
            return;
        }

        try {
            SearchResult result = SearchEngine.markAll(textArea, context);
            int count = result.getMarkedCount();
            if (count == 0) {
                matchLabel.setText("No results");
                matchLabel.setForeground(Color.RED);
            } else {
                matchLabel.setText(count + (count == 1 ? " match" : " matches"));
                matchLabel.setForeground(UIManager.getColor("Label.foreground"));
            }
        } catch (Exception ex) {
            matchLabel.setText("Invalid pattern");
            matchLabel.setForeground(Color.RED);
        }
    }
}
