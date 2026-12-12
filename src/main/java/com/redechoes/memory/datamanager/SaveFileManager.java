package com.redechoes.memory.datamanager;

import java.nio.file.Path;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

public class SaveFileManager {

    private final Path saveFile;
    private final Path tempFile;

    public SaveFileManager(Path saveFile) {
        this.saveFile = saveFile;
        this.tempFile = saveFile.resolveSibling(saveFile.getFileName() + ".tmp");
    }

    public boolean write(String content) {
        try {
            Path parent = saveFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(saveFile, content);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public String read() {
        try {
            return Files.readString(saveFile);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public boolean delete() {
        try {
            return Files.deleteIfExists(saveFile);
        } catch (IOException e) {
            return false;
        }
    }

}
