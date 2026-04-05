package com.bertgarretsen.guiflower.model;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public class RecentFiles {
    private static final int MAX = 10;
    private static final Preferences PREFS =
            Preferences.userNodeForPackage(RecentFiles.class);

    public void add(File file) {
        List<File> list = getAll();
        list.removeIf(f -> f.getAbsolutePath().equals(file.getAbsolutePath()));
        list.addFirst(file);
        if (list.size() > MAX) list = list.subList(0, MAX);
        save(list);
    }

    public List<File> getAll() {
        int count = PREFS.getInt("count", 0);
        List<File> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String path = PREFS.get("file." + i, null);
            if (path != null) list.add(new File(path));
        }
        return list;
    }

    public void clear() {
        save(List.of());
    }

    private void save(List<File> list) {
        PREFS.putInt("count", list.size());
        for (int i = 0; i < list.size(); i++)
            PREFS.put("file." + i, list.get(i).getAbsolutePath());
    }
}
