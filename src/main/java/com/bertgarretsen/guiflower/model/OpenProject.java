package com.bertgarretsen.guiflower.model;

import com.bertgarretsen.guiflower.decompiler.VineflowerDecompiler;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class OpenProject implements AutoCloseable {
    private final File file;
    private final JarFile jarFile;
    private final ClassEntry rootEntry;
    private final VineflowerDecompiler decompiler = new VineflowerDecompiler();
    private Map<String, String> decompileCache;

    public OpenProject(File file) throws IOException {
        this.file = file;
        this.jarFile = new JarFile(file);
        this.rootEntry = buildTree();
    }

    private ClassEntry buildTree() {
        ClassEntry root = new ClassEntry("(root)", "", true);
        Enumeration<JarEntry> entries = jarFile.entries();
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String name = entry.getName();
            if (!name.endsWith(".class") || name.contains("$")) continue;

            String[] segments = name.split("/");
            ClassEntry current = root;

            for (int i = 0; i < segments.length - 1; i++) {
                current = findOrCreatePackage(current, segments[i], buildPath(segments, i));
            }

            String className = segments[segments.length - 1].replace(".class", "");
            current.addChild(new ClassEntry(className, name, false));
        }
        return root;
    }

    private ClassEntry findOrCreatePackage(ClassEntry parent, String name, String path) {
        for (ClassEntry child : parent.getChildren()) {
            if (child.isPackage() && child.getName().equals(name)) return child;
        }
        ClassEntry pkg = new ClassEntry(name, path, true);
        parent.addChild(pkg);
        return pkg;
    }

    private String buildPath(String[] segments, int upToIndex) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= upToIndex; i++) {
            if (i > 0) sb.append('/');
            sb.append(segments[i]);
        }
        return sb.toString();
    }

    public synchronized DecompiledClass getOrDecompile(ClassEntry entry) {
        if (decompileCache == null) {
            try {
                decompileCache = decompiler.decompileJar(file);
            } catch (Exception e) {
                decompileCache = new HashMap<>();
                return new DecompiledClass(entry.getQualifiedName(),
                        "// Decompilation failed:\n// " + e.getMessage(), true);
            }
        }

        String key = entry.getQualifiedName();
        String source = decompileCache.get(key);

        if (source == null) {
            String noExt = key.endsWith(".class") ? key.substring(0, key.length() - 6) : key;
            source = decompileCache.get(noExt + ".class");
        }

        if (source == null) {
            String available = decompileCache.isEmpty() ? "(none)"
                    : decompileCache.keySet().stream().limit(5).toList().toString();
            return new DecompiledClass(key,
                    "// No source found for: " + key + "\n// Available keys (sample): " + available, true);
        }

        return new DecompiledClass(key, source, false);
    }

    public synchronized Map<String, String> getAllDecompiledSources() {
        if (decompileCache == null) {
            decompileCache = decompiler.decompileJar(file);
        }
        return decompileCache;
    }

    public List<ClassEntry> getAllClassEntries() {
        List<ClassEntry> leaves = new ArrayList<>();
        collectLeaves(rootEntry, leaves);
        return leaves;
    }

    private void collectLeaves(ClassEntry node, List<ClassEntry> acc) {
        for (ClassEntry child : node.getChildren()) {
            if (child.isPackage()) collectLeaves(child, acc);
            else acc.add(child);
        }
    }

    public String getDisplayName() {
        return file.getName();
    }

    public ClassEntry getRootEntry() {
        return rootEntry;
    }

    @Override
    public void close() throws IOException {
        jarFile.close();
    }
}
