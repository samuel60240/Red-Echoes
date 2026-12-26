package com.redechoes.game.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import com.jme3.math.Vector3f;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class GameSessionTest {

    private GameState sampleState() {
        return new GameState.Builder()
                .posizione(new Vector3f(1f, 2f, 3f))
                .inventario(List.of("torcia"))
                .capitolo(2)
                .indizi(List.of("diario"))
                .area(Area.LABORATORY)
                .build();
    }

    @Test
    @DisplayName("TC01 - the session exposes the area and position of the state")
    void tc01_session_exposesAreaAndPosition() {
        // act
        GameSession session = new GameSession(sampleState());

        // assert
        assertEquals(Area.LABORATORY, session.getArea());
        assertEquals(new Vector3f(1f, 2f, 3f), session.getPosition());
    }

    @Test
    @DisplayName("TC02 - toGameState returns the values of the initial state")
    void tc02_toGameState_returnsSameValues() {
        // arrange
        GameState original = sampleState();

        // act
        GameState result = new GameSession(original).toGameState();

        // assert
        assertEquals(original.getPosizione(), result.getPosizione());
        assertEquals(original.getInventario(), result.getInventario());
        assertEquals(original.getCapitolo(), result.getCapitolo());
        assertEquals(original.getIndizi(), result.getIndizi());
        assertEquals(original.getArea(), result.getArea());
    }

    @Test
    @DisplayName("TC03 - a null state is rejected")
    void tc03_constructor_rejectsNull() {
        // act + assert
        assertThrows(IllegalArgumentException.class, () -> new GameSession(null));
    }
}
