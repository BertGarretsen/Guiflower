package com.bertgarretsen.guiflower.decompiler;

import org.jetbrains.java.decompiler.main.decompiler.BaseDecompiler;
import org.jetbrains.java.decompiler.main.decompiler.PrintStreamLogger;
import org.jetbrains.java.decompiler.main.extern.IBytecodeProvider;
import org.jetbrains.java.decompiler.main.extern.IFernflowerLogger;
import org.jetbrains.java.decompiler.main.extern.IFernflowerPreferences;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class VineflowerDecompiler {

    private static final IBytecodeProvider BYTECODE_PROVIDER = new BytecodeProvider();
    private static final Map<String, Object> OPTIONS = new HashMap<>(IFernflowerPreferences.DEFAULTS);
    private static final IFernflowerLogger LOGGER = new PrintStreamLogger(System.out);

    public Map<String, String> decompileJar(File jarFile) {
        MemoryResultSaver saver = new MemoryResultSaver();
        BaseDecompiler decompiler = new BaseDecompiler(BYTECODE_PROVIDER, saver, OPTIONS, LOGGER);
        decompiler.addSource(jarFile);
        decompiler.decompileContext();
        return saver.getResults();
    }
}
