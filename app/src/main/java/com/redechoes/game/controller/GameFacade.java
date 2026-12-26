package com.redechoes.game.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.jme3.math.Vector3f;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameState;
import com.redechoes.memory.datamanager.DataManager;

import java.io.UncheckedIOException;
import java.util.List;

/** Single entry point for the menu to start, continue or load a game. */
public class GameFacade {

    private final DataManager dataManager;
    private final WorldInitializer worldInitializer;
    private final Gson gson = new Gson();

    public GameFacade(DataManager dataManager, WorldInitializer worldInitializer) {
        this.dataManager = dataManager;
        this.worldInitializer = worldInitializer;
    }

    /**
     * Creates a save with the default state and starts the world.
     *
     * @return false if the save cannot be created (I/O error or save directory not set);
     *         in that case the world is not started
     */
    public boolean newGame() {
        GameState state = new GameState.Builder().build();
        JsonObject data = gson.toJsonTree(state).getAsJsonObject();
        try {
            dataManager.createSave(data);
        } catch (UncheckedIOException | IllegalStateException e) {
            return false; // save failed (I/O or directory not set): the world does not start
        }
        worldInitializer.init(state);
        return true;
    }

    /**
     * Starts the world from the last used save.
     *
     * @return false if there are no saves or the save cannot be used
     */
    public boolean continueGame() {
        int id = dataManager.findLastSave();
        return id != -1 && loadGame(id);
    }

    /**
     * Starts the world from the given save. The save is selected only after its data has been checked.
     *
     * @return false if the save does not exist, is not valid or cannot be selected;
     *         in that case the world is not started and the selection does not change
     */
    public boolean loadGame(int id) {
        GameState state;
        try {
            state = readState(id);
            dataManager.selectSave(id);
        } catch (IllegalArgumentException | IllegalStateException | JsonParseException | UncheckedIOException e) {
            return false;
        }
        worldInitializer.init(state);
        return true;
    }

    /** Rebuilds the state through the Builder, which rejects missing or invalid values. */
    private GameState readState(int id) {
        JsonObject data = dataManager.getSaveData(id);
        Integer chapter = gson.fromJson(data.get("capitolo"), Integer.class);
        if (chapter == null) {
            throw new IllegalArgumentException("capitolo is missing");
        }
        GameState.Builder builder = new GameState.Builder()
                .posizione(gson.fromJson(data.get("posizione"), Vector3f.class))
                .inventario(readStrings(data, "inventario"))
                .capitolo(chapter)
                .indizi(readStrings(data, "indizi"));
        if (data.has("area")) {
            // Gson returns null for unknown names, and the Builder rejects null
            builder.area(gson.fromJson(data.get("area"), Area.class));
        } // else: save created before areas existed, the Builder default applies
        return builder.build();
    }

    private List<String> readStrings(JsonObject data, String field) {
        List<String> values = gson.fromJson(data.get(field), new TypeToken<List<String>>() { }.getType());
        if (values == null || values.contains(null)) {
            throw new IllegalArgumentException(field + " is missing or contains null");
        }
        return values;
    }
}
