package com.redechoes.menu.function.newGame;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.redechoes.memory.datamanager.DataManager;

import java.io.UncheckedIOException;

/** Single entry point for the menu to start a new game. */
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
     * @return false if the save cannot be written; in that case the world is not started
     */
    public boolean newGame() {
        GameState state = new GameState.Builder().build();
        JsonObject data = gson.toJsonTree(state).getAsJsonObject();
        try {
            dataManager.createSave(data);
        } catch (UncheckedIOException e) {
            return false;
        }
        worldInitializer.init(state);
        return true;
    }
}
