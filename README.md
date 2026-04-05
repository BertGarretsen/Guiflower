# Guiflower

A GUI application for decompiling and exploring Java JAR files.

## Features

- Open and browse JAR files with a hierarchical package/class tree
- Decompile Java bytecode with syntax highlighting and code folding
- Multi-tab project management with recent files tracking
- Full-project search with regex, whole-word, and match-case options
- Line-level navigation from search results
- Find usages (Alt+F7) to locate references to any identifier
- In-editor search (Ctrl+F)


## Building & Running

```bash
Run project:
./gradlew run

Build Jar:
./gradlew build

Build App-Image:
./gradlew jpackage
```

## Usage

1. Launch the application and use **File > Open** to open a JAR file.
2. Browse the class tree on the left to navigate packages and classes.
3. Click a class to decompile and view its source in the editor.
4. Use the **Search** panel to search across all decompiled classes in the project.
5. Place the cursor on an identifier and press **Alt+F7** to find all usages.

## Third-Party Libraries

| Library | Version | License | Purpose |
|---------|---------|---------|---------|
| [RSyntaxTextArea](https://github.com/bobbylight/RSyntaxTextArea) | 3.5.1 | [BSD-3-Clause](https://opensource.org/licenses/BSD-3-Clause) | Syntax-highlighted code editor with folding and search |
| [FlatLaf](https://github.com/JFormDesigner/FlatLaf) | 3.7.1 | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) | Modern dark look-and-feel for Swing |
| [Fernflower (Vineflower)](https://github.com/Vineflower/vineflower) | 1.2.1.16 | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) | Java bytecode decompilation engine |
