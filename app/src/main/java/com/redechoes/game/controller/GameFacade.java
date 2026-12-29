package com.redechoes.game.controller;

import com.redechoes.game.model.GameState;
import com.redechoes.game.model.SaveInfo;
import com.redechoes.game.model.SaveStorage;
import com.redechoes.memory.datamanager.DataManager;

import java.io.UncheckedIOException;
import java.util.List;

/** Single entry point for the menu to start, continue or load a game. */
public class GameFacade {

    private final DataManager dataManager;
    private final WorldInitializer worldInitializer;
    private final SaveStorage saveStorage;

    public GameFacade(DataManager dataManager, WorldInitializer worldInitializer) {
        this.dataManager = dataManager;
        this.saveStorage = new SaveStorage(dataManager);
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
        if (!saveStorage.create(state)) {
            return false; // the world does not start without a save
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
            state = saveStorage.read(id);
            dataManager.selectSave(id);
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException e) {
            return false;
        }
        worldInitializer.init(state);
        return true;
    }

    /** Returns the saves to show in the menu, starting from the last used one. */
    public List<SaveInfo> listSaves() {
        return saveStorage.list();
    }
}
