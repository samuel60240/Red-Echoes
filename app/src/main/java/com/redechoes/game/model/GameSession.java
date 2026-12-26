package com.redechoes.game.model;

import com.jme3.math.Vector3f;

/** The game being played, held in memory. It does not know the scene or the menu. */
public class GameSession {

    private final GameState state;

    public GameSession(GameState state) {
        if (state == null) {
            throw new IllegalArgumentException("state must not be null");
        }
        this.state = state;
    }

    public Area getArea() {
        return state.getArea();
    }

    /** Returns a copy: changing it does not change the session. */
    public Vector3f getPosition() {
        return state.getPosizione();
    }

    /** Returns the state to store in the save file. */
    public GameState toGameState() {
        return state;
    }
}
