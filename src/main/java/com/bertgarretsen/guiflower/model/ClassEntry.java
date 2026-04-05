package com.bertgarretsen.guiflower.model;

import java.util.ArrayList;
import java.util.List;

public class ClassEntry {
    private final String name;
    private final String qualifiedName;
    private final boolean isPackage;
    private final List<ClassEntry> children = new ArrayList<>();

    public ClassEntry(String name, String qualifiedName, boolean isPackage) {
        this.name = name;
        this.qualifiedName = qualifiedName;
        this.isPackage = isPackage;
    }

    public String getName() {
        return name;
    }

    public String getQualifiedName() {
        return qualifiedName;
    }

    public boolean isPackage() {
        return isPackage;
    }

    public List<ClassEntry> getChildren() {
        return children;
    }

    public void addChild(ClassEntry child) {
        children.add(child);
    }

    @Override
    public String toString() {
        return name;
    }
}
