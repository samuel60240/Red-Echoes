package com.redechoes.memory.datamanager;

import java.nio.file.Path;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class SaveFileManager {

    private final Path saveFile;
    private final Path tempFile;

    public SaveFileManager(Path saveFile) {
        this.saveFile = saveFile;
        this.tempFile = saveFile.resolveSibling(saveFile.getFileName() + ".tmp");
    }

    /**
     * Writes the content to a temporary file, then moves it onto the save file.
     * If any step fails, returns false and the previous save file is left untouched.
     */
    public boolean write(String content) {
        try {
            Path parent = saveFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(tempFile, content);
            replaceSaveFile();
            return true;
        } catch (IOException e) {
            deleteTempFile();
            return false;
        }
    }

    private void replaceSaveFile() throws IOException {
        try {
            Files.move(tempFile, saveFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tempFile, saveFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void deleteTempFile() {
        try {
            Files.deleteIfExists(tempFile);
        } catch (IOException e) {
            // Ignored: write() already reports the failure by returning false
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
