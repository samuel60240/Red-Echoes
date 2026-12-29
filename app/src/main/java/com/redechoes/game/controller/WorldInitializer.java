package com.redechoes.game.controller;

import com.jme3.app.state.AppState;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;

/** Starts the game world from a GameState and leaves the menu. */
public class WorldInitializer {

    private final AppState menuState;
    private final InGameState inGameState;

    /** The menu is a generic AppState, so that the game does not depend on the menu classes. */
    public WorldInitializer(AppState menuState, InGameState inGameState) {
        this.menuState = menuState;
        this.inGameState = inGameState;
    }

    /** Only for test fakes that override {@link #init}. */
    protected WorldInitializer() {
        this(null, null);
    }

    /** Starts the game first: if that fails, the menu is still visible. */
    public void init(GameState state) {
        inGameState.startGame(new GameSession(state));
        menuState.setEnabled(false);
    }
}
