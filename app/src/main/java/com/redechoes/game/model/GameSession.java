package com.redechoes.game.model;

import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The game being played, held in memory. It does not know the scene or the menu. */
public class GameSession {

    private final GameState state;
    private final Set<String> collected;
    private final List<GameSessionListener> listeners = new ArrayList<>();
    private final List<String> inventario;
    private final List<String> indizi;
    private Area area;
    private Vector3f position;

    public GameSession(GameState state) {
        if (state == null) {
            throw new IllegalArgumentException("state must not be null");
        }
        this.state = state;
        this.collected = new LinkedHashSet<>(state.getRaccolti());
        this.inventario = new ArrayList<>(state.getInventario());
        this.indizi = new ArrayList<>(state.getIndizi());
        this.area = state.getArea();
        this.position = state.getPosizione();
    }

    public void addListener(GameSessionListener listener) {
        listeners.add(listener);
    }

    public Area getArea() {
        return area;
    }

    /** Returns a copy: changing it does not change the session. */
    public Vector3f getPosition() {
        return position.clone();
    }

    /** Changes area and position together, so that a save never contains only one of the two. */
    public void enterArea(Area newArea, Vector3f newPosition) {
        if (newArea == null) {
            throw new IllegalArgumentException("area must not be null");
        }
        setPosition(newPosition);
        area = newArea;
        notifyProgress();
    }

    /** The position is copied. */
    public void setPosition(Vector3f newPosition) {
        if (newPosition == null) {
            throw new IllegalArgumentException("position must not be null");
        }
        position = newPosition.clone();
    }

    /**
     * Collects an object of the current area: its parameter "item" goes into the inventory or the clues.
     * An object that is already collected is ignored.
     */
    public void collect(MarkerInfo marker) {
        if (!marker.type().isCollectible()) {
            throw new IllegalArgumentException("not collectible: " + marker.type());
        }
        if (collected.add(marker.key(area))) {
            List<String> items = marker.type() == MarkerType.CLUE ? indizi : inventario;
            items.add(marker.params().get("item"));
            notifyProgress();
        }
    }

    /** The key is the one of MarkerInfo: area and id. */
    public boolean isCollected(String key) {
        return collected.contains(key);
    }

    /** Returns the state to store in the save file. */
    public GameState toGameState() {
        return new GameState.Builder()
                .posizione(position)
                .inventario(inventario)
                .capitolo(state.getCapitolo())
                .indizi(indizi)
                .area(area)
                .raccolti(List.copyOf(collected))
                .build();
    }

    private void notifyProgress() {
        listeners.forEach(GameSessionListener::onProgress);
    }
}
