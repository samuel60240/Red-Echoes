package com.redechoes.memory.datamanager;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class DataManager {

    private static DataManager instance;
    private static Path saveDirectory;
    private final Map<Integer,JsonObject> saves = new TreeMap<>();
    private final Gson gson = new Gson();
    private int nextId = 0;
    private int nextSequence = 0;
    private int currentSave = -1;

    private DataManager() {
        loadFromDisk();
    }

    private void loadFromDisk() {
        if (saveDirectory == null || !Files.isDirectory(saveDirectory)) {
            return; // nessuna cartella: si parte da zero
        }
        int maxId = -1;
        int maxSequence = -1;

        try (DirectoryStream<Path> files = Files.newDirectoryStream(saveDirectory, "save_*.json")) {
            for (Path file : files) {
                String name = file.getFileName().toString();          // "save_12.json"
                int id = Integer.parseInt(name.substring(5, name.length() - 5));

                String json = new SaveFileManager(file).read();
                JsonObject data = JsonParser.parseString(json).getAsJsonObject();
                saves.put(id, data);

                maxId = Math.max(maxId, id);
                maxSequence = Math.max(maxSequence, data.get("sequence").getAsInt());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        nextId = maxId + 1;
        nextSequence = maxSequence + 1;
    }

    // ---------- Singleton (TC01, TC02) ----------

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public static void reset() {
        instance=null;
    }

    public static void setSaveDirectory(Path dir) {
        saveDirectory=dir;
    }

    public List<Integer> listSaves() {
        return List.copyOf(saves.keySet());
    }

    public int getSaveCount() {

        return saves.size();
    }

    public boolean exists(int id) {
        return saves.containsKey(id);
    }

    public int createSave() {
        int id = nextId;

        JsonObject data = new JsonObject();
        data.addProperty("id", id);
        data.addProperty("sequence", nextSequence);

        Path file = saveDirectory.resolve("save_" + id + ".json");
        if (!new SaveFileManager(file).write(gson.toJson(data))) {
            throw new UncheckedIOException(new IOException("Cannot write " + file));
        }

        saves.put(id, data);
        nextId++;
        nextSequence++;
        currentSave = id;
        return id;
    }

    public void selectSave(int id) {
        if (!saves.containsKey(id)) {
            throw new IllegalArgumentException("Save not found: " + id);
        }
        currentSave = id;
    }

    public int getCurrentSave() {
        return currentSave;
    }

    public void overwriteSave() {
        if (currentSave == -1) {
                throw new IllegalStateException("No save selected");
            }
        writeSave(currentSave);
    }
    private void writeSave(int id) {
        JsonObject data = new JsonObject();
        data.addProperty("id", id);
        data.addProperty("sequence", nextSequence);

        Path file = saveDirectory.resolve("save_" + id + ".json");
        if (!new SaveFileManager(file).write(gson.toJson(data))) {
            throw new UncheckedIOException(new IOException("Cannot write " + file));
        }

        saves.put(id, data);
        nextSequence++;
    }

    public void deleteSave(int id) {
        if(!exists(id)){
            throw new IllegalArgumentException("Save not found: " + id);
        }
        Path file = saveDirectory.resolve("save_" + id + ".json");
        if (!new SaveFileManager(file).delete() && Files.exists(file)) {
            throw new UncheckedIOException(new IOException("Cannot delete " + file));
        }


        saves.remove(id);
        if(currentSave==id) currentSave= -1;
    }

    public void loadLastSave() {
        int lastId = -1;
        int lastSequence = -1;

        for (Map.Entry<Integer, JsonObject> entry : saves.entrySet()) {
            int sequence = entry.getValue().get("sequence").getAsInt();
            if (sequence > lastSequence) {
                lastSequence = sequence;
                lastId = entry.getKey();
            }
        }
        currentSave = lastId;
    }
}
