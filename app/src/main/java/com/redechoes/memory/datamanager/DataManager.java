package com.redechoes.memory.datamanager;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/** Not thread-safe: use it only from the game thread. */
public class DataManager {

    // Nomi dei campi dentro ogni file save_<id>.json
    private static final String FIELD_ID = "id";
    private static final String FIELD_LAST_USED = "lastUsed";
    private static final String FIELD_SAVED_AT = "savedAt"; // UTC, only shown to the player: the order is lastUsed
    private static final String OLD_FIELD_SEQUENCE = "sequence"; // nome usato dai file vecchi

    private static DataManager instance;
    private static Path saveDirectory;

    private final Map<Integer, JsonObject> saves = new TreeMap<>();
    private final Gson gson = new Gson();

    private int nextId = 0;        // id da dare al prossimo salvataggio NUOVO
    private int nextSequence = 0;  // valore da scrivere in "lastUsed" al prossimo uso
    private int currentSave = -1;  // -1 = nessun salvataggio selezionato

    private DataManager() {
        loadFromDisk();
    }

    // ---------- Caricamento all'avvio ----------

    private void loadFromDisk() {
        if (saveDirectory == null || !Files.isDirectory(saveDirectory)) {
            return; // nessuna cartella: si parte da zero
        }
        int maxId = -1;
        int maxSequence = -1;

        try (DirectoryStream<Path> files = Files.newDirectoryStream(saveDirectory, "save_*.json")) {
            for (Path file : files) {
                JsonObject data;
                try {
                    data = JsonParser.parseString(new SaveFileManager(file).read()).getAsJsonObject();
                } catch (RuntimeException e) {
                    continue; // file illeggibile o non JSON: lo salto
                }
                if (!data.has(FIELD_ID)) {
                    continue; // non è un nostro salvataggio
                }
                int id = data.get(FIELD_ID).getAsInt();
                int lastUsed = readLastUsed(data);

                saves.put(id, data);
                maxId = Math.max(maxId, id);
                maxSequence = Math.max(maxSequence, lastUsed);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        nextId = maxId + 1;
        nextSequence = maxSequence + 1;
    }

    /** Legge "lastUsed"; accetta anche il vecchio campo "sequence"; -1 se manca. */
    private static int readLastUsed(JsonObject data) {
        JsonElement value = data.has(FIELD_LAST_USED) ? data.get(FIELD_LAST_USED) : data.get(OLD_FIELD_SEQUENCE);
        return value == null ? -1 : value.getAsInt();
    }

    // ---------- Singleton (TC01, TC02) ----------

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public static void reset() {
        instance = null;
    }

    public static void setSaveDirectory(Path dir) {
        saveDirectory = dir;
    }

    // ---------- Consultazione ----------

    public List<Integer> listSaves() {
        return List.copyOf(saves.keySet());
    }

    /** Returns the ids starting from the last used save. */
    public List<Integer> listSavesByLastUse() {
        Comparator<Integer> byLastUse = Comparator.comparingInt(id -> readLastUsed(saves.get(id)));
        return saves.keySet().stream().sorted(byLastUse.reversed()).toList();
    }

    public int getSaveCount() {
        return saves.size();
    }

    public boolean exists(int id) {
        return saves.containsKey(id);
    }

    public int getCurrentSave() {
        return currentSave;
    }

    /** Returns a copy of the save data: changing it does not change the save. */
    public JsonObject getSaveData(int id) {
        if (!exists(id)) {
            throw new IllegalArgumentException("Save not found: " + id);
        }
        return saves.get(id).deepCopy();
    }

    /** Returns the id of the last used save without selecting it; -1 if there are no saves. */
    public int findLastSave() {
        int lastId = -1;
        int lastSequence = -1;

        for (Map.Entry<Integer, JsonObject> entry : saves.entrySet()) {
            int lastUsed = readLastUsed(entry.getValue());
            if (lastUsed > lastSequence) {
                lastSequence = lastUsed;
                lastId = entry.getKey();
            }
        }
        return lastId;
    }

    // ---------- Operazioni ----------

    /** Crea un salvataggio vuoto (senza dati di partita). */
    public int createSave() {
        return createSave(new JsonObject());
    }

    /**
     * Crea un nuovo salvataggio con i dati della partita e lo rende quello corrente.
     * I dati vengono copiati: modificarli dopo non cambia il salvataggio.
     * "id", "lastUsed" e "savedAt" li assegna sempre il DataManager.
     */
    public int createSave(JsonObject data) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        int id = nextId;
        writeSave(id, withDate(data));
        nextId++;
        currentSave = id;
        return id;
    }

    /** Seleziona un salvataggio e lo segna come ultimo usato, così Continua lo riprende. */
    public void selectSave(int id) {
        if (!saves.containsKey(id)) {
            throw new IllegalArgumentException("Save not found: " + id);
        }
        writeSave(id);
        currentSave = id;
    }

    public void overwriteSave() {
        if (currentSave == -1) {
            throw new IllegalStateException("No save selected");
        }
        writeSave(currentSave, withDate(saves.get(currentSave)));
    }

    /**
     * Replaces the game data of the current save. The data is copied.
     * "id", "lastUsed" and "savedAt" are always assigned by the DataManager.
     */
    public void overwriteSave(JsonObject data) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        if (currentSave == -1) {
            throw new IllegalStateException("No save selected");
        }
        writeSave(currentSave, withDate(data));
    }

    /**
     * Like {@link #overwriteSave(JsonObject)}, but the file is written by fileThread.
     * Only the write runs there: everything else, completeSave included, belongs to the caller's thread.
     */
    public PendingSave overwriteSave(JsonObject data, Executor fileThread) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        if (currentSave == -1) {
            throw new IllegalStateException("No save selected");
        }
        JsonObject copy = withDate(data);
        copy.addProperty(FIELD_ID, currentSave);
        copy.addProperty(FIELD_LAST_USED, nextSequence);
        nextSequence++;
        SaveFileManager file = new SaveFileManager(fileOf(currentSave));
        String content = gson.toJson(copy);
        return new PendingSave(currentSave, copy,
                CompletableFuture.supplyAsync(() -> file.write(content), fileThread));
    }

    /**
     * Ends a save written in another thread: the data in memory changes only if the write succeeded.
     *
     * @return false if the write failed
     */
    public boolean completeSave(PendingSave save) {
        if (!save.isDone()) {
            throw new IllegalStateException("The save is still being written");
        }
        if (!save.isWritten()) {
            return false;
        }
        saves.put(save.id(), save.data());
        return true;
    }

    public void deleteSave(int id) {
        if (!exists(id)) {
            throw new IllegalArgumentException("Save not found: " + id);
        }
        Path file = fileOf(id);
        if (!new SaveFileManager(file).delete() && Files.exists(file)) {
            throw new UncheckedIOException(new IOException("Cannot delete " + file));
        }
        saves.remove(id);
        if (currentSave == id) {
            currentSave = -1;
        }
    }

    /** Seleziona il salvataggio usato per ultimo; -1 se non ce ne sono. */
    public void loadLastSave() {
        currentSave = findLastSave();
    }

    // ---------- Supporto ----------

    /**
     * Scrive il salvataggio su disco con un nuovo valore di "lastUsed".
     * Parte dai dati che il salvataggio ha già, così non perde nulla.
     * La memoria cambia solo se la scrittura riesce.
     */
    private void writeSave(int id) {
        JsonObject existing = saves.get(id);
        writeSave(id, existing == null ? new JsonObject() : existing.deepCopy());
    }

    /** Scrive i dati su disco aggiungendo id e lastUsed. */
    private void writeSave(int id, JsonObject data) {
        data.addProperty(FIELD_ID, id);
        data.addProperty(FIELD_LAST_USED, nextSequence);

        Path file = fileOf(id);
        if (!new SaveFileManager(file).write(gson.toJson(data))) {
            throw new UncheckedIOException(new IOException("Cannot write " + file));
        }
        saves.put(id, data);
        nextSequence++;
    }

    /** Returns a copy of the data with the current date. Not used by selectSave: loading is not saving. */
    private static JsonObject withDate(JsonObject data) {
        JsonObject copy = data.deepCopy();
        copy.addProperty(FIELD_SAVED_AT, Instant.now().toString());
        return copy;
    }

    private Path fileOf(int id) {
        if (saveDirectory == null) {
            throw new IllegalStateException("Save directory not set: call setSaveDirectory first");
        }
        return saveDirectory.resolve("save_" + id + ".json");
    }
}
