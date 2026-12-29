package com.redechoes.game.model;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.jme3.math.Vector3f;
import com.redechoes.memory.datamanager.DataManager;
import com.redechoes.memory.datamanager.PendingSave;

import java.io.UncheckedIOException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;

/** Translates between GameState and the JSON of the saves. */
public class SaveStorage {

    private final DataManager dataManager;
    private final Gson gson = new Gson();

    public SaveStorage(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /** Returns false if the save cannot be created (I/O error or save directory not set). */
    public boolean create(GameState state) {
        try {
            dataManager.createSave(toJson(state));
            return true;
        } catch (UncheckedIOException | IllegalStateException e) {
            return false;
        }
    }

    /** Replaces the current save. Only the file is written in fileThread. */
    public PendingSave overwrite(GameState state, Executor fileThread) {
        return dataManager.overwriteSave(toJson(state), fileThread);
    }

    /** Returns false if the write failed. */
    public boolean complete(PendingSave save) {
        return dataManager.completeSave(save);
    }

    /**
     * Rebuilds the state through the Builder, which rejects missing or invalid values.
     *
     * @throws IllegalArgumentException if the save does not exist or is not valid
     */
    public GameState read(int id) {
        try {
            return toState(dataManager.getSaveData(id));
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("Invalid save: " + id, e);
        }
    }

    /** Starts from the last used save; invalid saves are left out. */
    public List<SaveInfo> list() {
        List<SaveInfo> infos = new ArrayList<>();
        for (int id : dataManager.listSavesByLastUse()) {
            try {
                infos.add(new SaveInfo(id, read(id).getArea(), readDate(id)));
            } catch (IllegalArgumentException e) {
                // not a valid save: it could not be loaded anyway
            }
        }
        return infos;
    }

    private JsonObject toJson(GameState state) {
        return gson.toJsonTree(state).getAsJsonObject();
    }

    private GameState toState(JsonObject data) {
        Integer chapter = gson.fromJson(data.get("capitolo"), Integer.class);
        if (chapter == null) {
            throw new IllegalArgumentException("capitolo is missing");
        }
        GameState.Builder builder = new GameState.Builder()
                .posizione(gson.fromJson(data.get("posizione"), Vector3f.class))
                .inventario(readStrings(data, "inventario"))
                .capitolo(chapter)
                .indizi(readStrings(data, "indizi"));
        // fields added later: if they are missing, the Builder defaults apply
        if (data.has("area")) {
            // Gson returns null for unknown names, and the Builder rejects null
            builder.area(gson.fromJson(data.get("area"), Area.class));
        }
        if (data.has("raccolti")) {
            builder.raccolti(readStrings(data, "raccolti"));
        }
        return builder.build();
    }

    private List<String> readStrings(JsonObject data, String field) {
        List<String> values = gson.fromJson(data.get(field), new TypeToken<List<String>>() { }.getType());
        if (values == null || values.contains(null)) {
            throw new IllegalArgumentException(field + " is missing or contains null");
        }
        return values;
    }

    /** The date is only shown to the player: without a readable one the save is still valid. */
    private Optional<Instant> readDate(int id) {
        JsonElement date = dataManager.getSaveData(id).get("savedAt");
        if (date == null || !date.isJsonPrimitive()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Instant.parse(date.getAsString()));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
