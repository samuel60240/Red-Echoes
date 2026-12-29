package com.redechoes.game.model;

import com.jme3.math.Vector3f;

/** The game being played, held in memory. It does not know the scene or the menu. */
public class GameSession {

    private final GameState state;
    private Vector3f position;

    public GameSession(GameState state) {
        if (state == null) {
            throw new IllegalArgumentException("state must not be null");
        }
        this.state = state;
        this.position = state.getPosizione();
    }

    public Area getArea() {
        return state.getArea();
    }

    /** Returns a copy: changing it does not change the session. */
    public Vector3f getPosition() {
        return position.clone();
    }

    /** The position is copied. */
    public void setPosition(Vector3f newPosition) {
        if (newPosition == null) {
            throw new IllegalArgumentException("position must not be null");
        }
        position = newPosition.clone();
    }

    /** Returns the state to store in the save file. */
    public GameState toGameState() {
        return new GameState.Builder()
                .posizione(position)
                .inventario(state.getInventario())
                .capitolo(state.getCapitolo())
                .indizi(state.getIndizi())
                .area(state.getArea())
                .build();
    }
}
