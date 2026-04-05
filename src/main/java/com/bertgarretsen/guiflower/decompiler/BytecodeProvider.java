package com.bertgarretsen.guiflower.decompiler;

import org.jetbrains.java.decompiler.main.extern.IBytecodeProvider;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class BytecodeProvider implements IBytecodeProvider {


    @Override
    public byte[] getBytecode(String externalPath, String internalPath) throws IOException {
        File file = new File(externalPath);

        if (internalPath == null) {
            try (InputStream in = new FileInputStream(file)) {
                return in.readAllBytes();
            }
        } else {
            try (ZipFile zip = new ZipFile(file)) {
                ZipEntry entry = zip.getEntry(internalPath);
                if (entry != null) {
                    try (InputStream in = zip.getInputStream(entry)) {
                        return in.readAllBytes();
                    }
                }
            }
            throw new IOException("Entry not found: " + internalPath);
        }
    }
}
