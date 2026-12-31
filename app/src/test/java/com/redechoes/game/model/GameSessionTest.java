package com.redechoes.game.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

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

    // ---------- Position ----------

    @Test
    @DisplayName("TC04 - setPosition updates the position and keeps the other values")
    void tc04_setPosition_updatesOnlyThePosition() {
        // arrange
        GameState original = sampleState();
        GameSession session = new GameSession(original);

        // act
        session.setPosition(new Vector3f(7f, 8f, 9f));

        // assert
        GameState result = session.toGameState();
        assertEquals(new Vector3f(7f, 8f, 9f), session.getPosition());
        assertEquals(new Vector3f(7f, 8f, 9f), result.getPosizione());
        assertEquals(original.getInventario(), result.getInventario());
        assertEquals(original.getCapitolo(), result.getCapitolo());
        assertEquals(original.getIndizi(), result.getIndizi());
        assertEquals(original.getArea(), result.getArea());
    }

    @Test
    @DisplayName("TC05 - changing the position passed in or returned does not change the session")
    void tc05_position_isCopied() {
        // arrange
        GameSession session = new GameSession(sampleState());
        Vector3f position = new Vector3f(7f, 8f, 9f);
        session.setPosition(position);

        // act
        position.x = 100f;
        session.getPosition().y = 100f;

        // assert
        assertEquals(new Vector3f(7f, 8f, 9f), session.getPosition());
    }

    @Test
    @DisplayName("TC06 - a null position is rejected")
    void tc06_setPosition_rejectsNull() {
        // arrange
        GameSession session = new GameSession(sampleState());

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> session.setPosition(null));
        assertEquals(new Vector3f(1f, 2f, 3f), session.getPosition());
    }

    // ---------- Area ----------

    @Test
    @DisplayName("TC07 - enterArea changes area and position and keeps the other values")
    void tc07_enterArea_changesAreaAndPosition() {
        // arrange
        GameState original = new GameState.Builder().capitolo(2).inventario(List.of("torch"))
                .indizi(List.of("note")).area(Area.OPEN_WORLD).build();
        GameSession session = new GameSession(original);

        // act
        session.enterArea(Area.LABORATORY, new Vector3f(7f, 8f, 9f));

        // assert
        GameState result = session.toGameState();
        assertEquals(Area.LABORATORY, session.getArea());
        assertEquals(new Vector3f(7f, 8f, 9f), session.getPosition());
        assertEquals(Area.LABORATORY, result.getArea());
        assertEquals(new Vector3f(7f, 8f, 9f), result.getPosizione());
        assertEquals(original.getInventario(), result.getInventario());
        assertEquals(original.getCapitolo(), result.getCapitolo());
        assertEquals(original.getIndizi(), result.getIndizi());
    }

    @Test
    @DisplayName("TC08 - enterArea rejects null values and changes nothing")
    void tc08_enterArea_rejectsNull() {
        // arrange
        GameSession session = new GameSession(new GameState.Builder()
                .area(Area.OPEN_WORLD).posizione(new Vector3f(1f, 2f, 3f)).build());

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> session.enterArea(null, new Vector3f()));
        assertThrows(IllegalArgumentException.class, () -> session.enterArea(Area.LABORATORY, null));
        assertEquals(Area.OPEN_WORLD, session.getArea());
        assertEquals(new Vector3f(1f, 2f, 3f), session.getPosition());
    }

    // ---------- Collected objects ----------

    private static MarkerInfo marker(MarkerType type, String id, String item) {
        return new MarkerInfo(type, id, Map.of("item", item));
    }

    @Test
    @DisplayName("TC09 - collecting equipment adds its item to the inventory and marks the object")
    void tc09_collect_equipment() {
        // arrange
        GameSession session = new GameSession(sampleState());
        assertFalse(session.isCollected("LABORATORY/case_1"));

        // act
        session.collect(marker(MarkerType.EQUIPMENT, "case_1", "scanner"));

        // assert: the key says which object, the item says what was obtained
        assertTrue(session.isCollected("LABORATORY/case_1"));
        assertFalse(session.isCollected("scanner"));
        assertEquals(List.of("torcia", "scanner"), session.toGameState().getInventario());
        assertEquals(List.of("diario"), session.toGameState().getIndizi());
    }

    @Test
    @DisplayName("TC10 - collecting a clue adds its item to the clues and marks the object")
    void tc10_collect_clue() {
        // arrange
        GameSession session = new GameSession(sampleState());

        // act
        session.collect(marker(MarkerType.CLUE, "desk_1", "recording"));

        // assert
        assertTrue(session.isCollected("LABORATORY/desk_1"));
        assertEquals(List.of("diario", "recording"), session.toGameState().getIndizi());
        assertEquals(List.of("torcia"), session.toGameState().getInventario());
    }

    @Test
    @DisplayName("TC11 - an object counts once, but two objects can give the same item")
    void tc11_collect_countsObjectsOnce() {
        // arrange
        GameSession session = new GameSession(new GameState.Builder().build());

        // act
        session.collect(marker(MarkerType.EQUIPMENT, "case_1", "battery"));
        session.collect(marker(MarkerType.EQUIPMENT, "case_1", "battery"));
        session.collect(marker(MarkerType.EQUIPMENT, "case_2", "battery"));

        // assert
        assertEquals(List.of("battery", "battery"), session.toGameState().getInventario());
    }

    @Test
    @DisplayName("TC12 - the same id in two areas means two different objects")
    void tc12_collect_separatesAreas() {
        // arrange
        GameSession session = new GameSession(new GameState.Builder().area(Area.OPEN_WORLD).build());

        // act
        session.collect(marker(MarkerType.CLUE, "clue_1", "footprint"));
        session.enterArea(Area.LABORATORY, new Vector3f());

        // assert
        assertTrue(session.isCollected("OPEN_WORLD/clue_1"));
        assertFalse(session.isCollected("LABORATORY/clue_1"));

        session.collect(marker(MarkerType.CLUE, "clue_1", "recording"));
        assertTrue(session.isCollected("LABORATORY/clue_1"));
        assertEquals(List.of("footprint", "recording"), session.toGameState().getIndizi());
    }

    @Test
    @DisplayName("TC13 - a door cannot be collected")
    void tc13_collect_rejectsOtherTypes() {
        // arrange
        GameSession session = new GameSession(sampleState());

        // act + assert
        assertThrows(IllegalArgumentException.class,
                () -> session.collect(marker(MarkerType.DOOR, "door_1", "scanner")));
        assertFalse(session.isCollected("LABORATORY/door_1"));
        assertEquals(List.of("torcia"), session.toGameState().getInventario());
        assertEquals(List.of("diario"), session.toGameState().getIndizi());
    }
}
