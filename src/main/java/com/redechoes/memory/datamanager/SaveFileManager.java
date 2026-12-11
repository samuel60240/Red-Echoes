package com.redechoes.memory.datamanager;

public class SaveFileManager {

    public boolean write(String content) {
        try {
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
