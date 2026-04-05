package com.bertgarretsen.guiflower.decompiler;

import org.jetbrains.java.decompiler.main.extern.IResultSaver;

import java.util.HashMap;
import java.util.Map;
import java.util.jar.Manifest;

public class MemoryResultSaver implements IResultSaver {
    private final Map<String, String> results = new HashMap<>();

    public Map<String, String> getResults() {
        return results;
    }

    @Override
    public void saveClassFile(String path, String qualifiedName, String entryName,
                              String content, int[] mapping) {
        if (content != null) {
            results.put(entryName, content);
            results.put(qualifiedName + ".class", content);
        }
    }

    @Override
    public void saveClassEntry(String path, String archiveName, String qualifiedName,
                               String entryName, String content) {
        if (content != null) {
            results.put(entryName, content);
            results.put(qualifiedName + ".class", content);
        }
    }

    @Override
    public void saveFolder(String path) {
    }

    @Override
    public void copyFile(String source, String path, String entryName) {
    }

    @Override
    public void createArchive(String path, String archiveName, Manifest manifest) {
    }

    @Override
    public void saveDirEntry(String path, String archiveName, String entryName) {
    }

    @Override
    public void copyEntry(String source, String path, String archiveName, String entry) {
    }

    @Override
    public void closeArchive(String path, String archiveName) {
    }
}
