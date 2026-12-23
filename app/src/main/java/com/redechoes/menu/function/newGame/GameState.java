package com.redechoes.menu.function.newGame;

import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * State of a game, stored in the save file as JSON through Gson.
 * The field names are also the JSON keys.
 *
 * <p>Instances are created with a {@link Builder} rather than a factory, so that games
 * with different starting parameters (tests, trial games) can be created.
 */
public class GameState {

    private final Vector3f posizione;
    private final List<String> inventario;
    private final int capitolo;
    private final List<String> indizi;

    private GameState(Builder builder) {
        this.posizione = new Vector3f(builder.posizione);
        this.inventario = new ArrayList<>(builder.inventario);
        this.capitolo = builder.capitolo;
        this.indizi = new ArrayList<>(builder.indizi);
    }

    /** Returns a copy: changing it does not change the state. */
    public Vector3f getPosizione() {
        return new Vector3f(posizione);
    }

    public List<String> getInventario() {
        return Collections.unmodifiableList(inventario);
    }

    public int getCapitolo() {
        return capitolo;
    }

    public List<String> getIndizi() {
        return Collections.unmodifiableList(indizi);
    }

    /** Builds a GameState; fields that are not set keep the values of a new game. */
    public static class Builder {

        private Vector3f posizione = new Vector3f(0f, 0f, 0f);
        private List<String> inventario = List.of();
        private int capitolo = 1;
        private List<String> indizi = List.of();

        public Builder posizione(Vector3f p) {
            if (p == null) {
                throw new IllegalArgumentException("posizione must not be null");
            }
            this.posizione = new Vector3f(p);
            return this;
        }

        public Builder inventario(List<String> oggetti) {
            if (oggetti == null) {
                throw new IllegalArgumentException("inventario must not be null");
            }
            this.inventario = List.copyOf(oggetti);
            return this;
        }

        public Builder capitolo(int c) {
            if (c < 1) {
                throw new IllegalArgumentException("capitolo must be at least 1: " + c);
            }
            this.capitolo = c;
            return this;
        }

        public Builder indizi(List<String> lista) {
            if (lista == null) {
                throw new IllegalArgumentException("indizi must not be null");
            }
            this.indizi = List.copyOf(lista);
            return this;
        }

        public GameState build() {
            return new GameState(this);
        }
    }
}
