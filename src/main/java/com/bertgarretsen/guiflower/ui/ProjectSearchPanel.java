package com.bertgarretsen.guiflower.ui;


import com.bertgarretsen.guiflower.model.ClassEntry;
import com.bertgarretsen.guiflower.model.OpenProject;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class ProjectSearchPanel extends JPanel {
    private final OpenProject project;
    private final JTextField queryField = new JTextField(24);
    private final JCheckBox matchCase = new JCheckBox("Match case");
    private final JCheckBox wholeWord = new JCheckBox("Whole word");
    private final JLabel statusLabel = new JLabel("Ready");
    private final DefaultListModel<SearchHit> listModel = new DefaultListModel<>();
    private final JList<SearchHit> resultList = new JList<>(listModel);
    private SwingWorker<Void, SearchHit> activeWorker;

    public ProjectSearchPanel(OpenProject project, BiConsumer<ClassEntry, Integer> onClassOpen) {
        this.project = project;
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIManager.getColor("Separator.foreground")));
        setPreferredSize(new Dimension(0, 180));

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(resultList), BorderLayout.CENTER);

        resultList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                SearchHit hit = resultList.getSelectedValue();
                if (hit != null) onClassOpen.accept(hit.classEntry(), hit.lineNumber());
            }
        });

        setVisible(false);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));

        JButton closeButton = new JButton("✕");
        closeButton.setMargin(new Insets(1, 4, 1, 4));
        closeButton.setFocusable(false);
        closeButton.addActionListener(e -> close());

        JButton searchButton = new JButton("Search");
        searchButton.setFocusable(false);
        searchButton.addActionListener(e -> startSearch());

        queryField.addActionListener(e -> startSearch());
        queryField.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "hide");
        queryField.getActionMap().put("hide", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                close();
            }
        });

        bar.add(closeButton);
        bar.add(new JLabel("Search in project:"));
        bar.add(queryField);
        bar.add(searchButton);
        bar.add(matchCase);
        bar.add(wholeWord);
        bar.add(statusLabel);
        return bar;
    }

    public void open() {
        setVisible(true);
        queryField.requestFocusInWindow();
        queryField.selectAll();
    }

    public void openWithQuery(String identifier) {
        queryField.setText(identifier);
        wholeWord.setSelected(true);
        matchCase.setSelected(true);
        setVisible(true);
        startSearch();
    }

    public void close() {
        if (activeWorker != null && !activeWorker.isDone()) activeWorker.cancel(true);
        setVisible(false);
    }

    private void startSearch() {
        if (activeWorker != null && !activeWorker.isDone()) activeWorker.cancel(true);

        String query = queryField.getText().strip();
        if (query.isEmpty()) return;

        boolean caseSensitive = matchCase.isSelected();
        boolean wholeWordMatch = wholeWord.isSelected();
        listModel.clear();
        statusLabel.setText("Searching…");

        Pattern wordPattern;
        if (wholeWordMatch) {
            int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
            try {
                wordPattern = Pattern.compile("\\b" + Pattern.quote(query) + "\\b", flags);
            } catch (PatternSyntaxException ex) {
                statusLabel.setText("Invalid pattern");
                return;
            }
        } else {
            wordPattern = null;
        }

        activeWorker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                Map<String, String> sources = project.getAllDecompiledSources();
                List<ClassEntry> leaves = project.getAllClassEntries();

                for (ClassEntry entry : leaves) {
                    if (isCancelled()) break;
                    String key = entry.getQualifiedName();
                    String source = sources.get(key);
                    if (source == null) continue;

                    String[] lines = source.split("\n", -1);
                    for (int i = 0; i < lines.length; i++) {
                        String line = lines[i];
                        boolean matches = wordPattern != null ? wordPattern.matcher(line).find() : (caseSensitive ? line.contains(query) : line.toLowerCase().contains(query.toLowerCase()));
                        if (matches) {
                            publish(new SearchHit(entry, line, i + 1));
                        }
                    }
                }
                return null;
            }

            @Override
            protected void process(List<SearchHit> hits) {
                for (SearchHit hit : hits) listModel.addElement(hit);
                statusLabel.setText(listModel.size() + " result(s)…");
            }

            @Override
            protected void done() {
                if (!isCancelled()) {
                    int count = listModel.size();
                    statusLabel.setText(count == 0 ? "No results" : count + " result(s)");
                }
            }
        };
        activeWorker.execute();
    }

    record SearchHit(ClassEntry classEntry, String matchedLine, int lineNumber) {
        @Override
        public String toString() {
            return classEntry.getName() + "  —  line " + lineNumber + ": " + matchedLine.strip();
        }
    }
}
