package com.redechoes.game.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.jme3.math.Vector3f;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class GameStateTest {

    private final Gson gson = new Gson();

    // ---------- Valori di default ----------

    @Test
    @DisplayName("TC01 - build() without settings returns the values of a new game")
    void tc01_build_withoutSettings_returnsDefaultValues() {
        // act
        GameState state = new GameState.Builder().build();

        // assert
        assertEquals(new Vector3f(0f, 0f, 0f), state.getPosizione());
        assertTrue(state.getInventario().isEmpty());
        assertEquals(1, state.getCapitolo());
        assertTrue(state.getIndizi().isEmpty());
    }

    // ---------- Impostazione dei campi ----------

    @Test
    @DisplayName("TC02 - setting one field leaves the others at their default values")
    void tc02_build_withOneField_keepsOtherDefaults() {
        // act
        GameState state = new GameState.Builder()
                .capitolo(3)
                .build();

        // assert
        assertEquals(3, state.getCapitolo());
        assertEquals(new Vector3f(0f, 0f, 0f), state.getPosizione());
        assertTrue(state.getInventario().isEmpty());
        assertTrue(state.getIndizi().isEmpty());
    }

    @Test
    @DisplayName("TC03 - all fields set by chaining end up in the GameState")
    void tc03_build_withAllFields_setsEveryField() {
        // act
        GameState state = new GameState.Builder()
                .posizione(new Vector3f(1f, 2f, 3f))
                .inventario(List.of("torcia", "chiave"))
                .capitolo(2)
                .indizi(List.of("diario"))
                .build();

        // assert
        assertEquals(new Vector3f(1f, 2f, 3f), state.getPosizione());
        assertEquals(List.of("torcia", "chiave"), state.getInventario());
        assertEquals(2, state.getCapitolo());
        assertEquals(List.of("diario"), state.getIndizi());
    }

    // ---------- Copia difensiva ----------

    @Test
    @DisplayName("TC04 - changing the lists passed to the Builder after build() does not change the GameState")
    void tc04_build_changingInputListsAfterBuild_doesNotChangeState() {
        // arrange
        List<String> inventario = new ArrayList<>(List.of("torcia"));
        List<String> indizi = new ArrayList<>(List.of("diario"));
        GameState state = new GameState.Builder()
                .inventario(inventario)
                .indizi(indizi)
                .build();

        // act
        inventario.add("chiave");
        indizi.clear();

        // assert
        assertEquals(List.of("torcia"), state.getInventario());
        assertEquals(List.of("diario"), state.getIndizi());
    }

    @Test
    @DisplayName("TC05 - the lists returned by the getters cannot be modified")
    void tc05_getters_returnUnmodifiableLists() {
        // arrange
        GameState state = new GameState.Builder().build();

        // act + assert
        assertThrows(UnsupportedOperationException.class, () -> state.getInventario().add("chiave"));
        assertThrows(UnsupportedOperationException.class, () -> state.getIndizi().add("diario"));
    }

    @Test
    @DisplayName("TC06 - changing the position passed in or returned does not change the GameState")
    void tc06_posizione_isCopied() {
        // arrange
        Vector3f start = new Vector3f(1f, 2f, 3f);
        GameState state = new GameState.Builder().posizione(start).build();

        // act
        start.set(9f, 9f, 9f);
        state.getPosizione().set(7f, 7f, 7f);

        // assert
        assertEquals(new Vector3f(1f, 2f, 3f), state.getPosizione());
    }

    // ---------- Valori non validi ----------

    @Test
    @DisplayName("TC07 - chapter below 1 is rejected, chapter 1 is accepted (boundary value)")
    void tc07_capitolo_belowOne_isRejected() {
        // act + assert
        assertThrows(IllegalArgumentException.class, () -> new GameState.Builder().capitolo(0));
        assertThrows(IllegalArgumentException.class, () -> new GameState.Builder().capitolo(-1));
        assertDoesNotThrow(() -> new GameState.Builder().capitolo(1));
    }

    @Test
    @DisplayName("TC08 - null values are rejected")
    void tc08_nullValues_areRejected() {
        // act + assert
        assertThrows(IllegalArgumentException.class, () -> new GameState.Builder().posizione(null));
        assertThrows(IllegalArgumentException.class, () -> new GameState.Builder().inventario(null));
        assertThrows(IllegalArgumentException.class, () -> new GameState.Builder().indizi(null));
    }

    // ---------- JSON ----------

    @Test
    @DisplayName("TC09 - the JSON has the fields posizione, inventario, capitolo, indizi")
    void tc09_toJson_hasExpectedShape() {
        // arrange
        GameState state = new GameState.Builder().build();

        // act
        JsonObject json = gson.toJsonTree(state).getAsJsonObject();

        // assert
        JsonObject posizione = json.getAsJsonObject("posizione");
        assertEquals(0f, posizione.get("x").getAsFloat());
        assertEquals(0f, posizione.get("y").getAsFloat());
        assertEquals(0f, posizione.get("z").getAsFloat());
        assertEquals(0, json.getAsJsonArray("inventario").size());
        assertEquals(1, json.get("capitolo").getAsInt());
        assertEquals(0, json.getAsJsonArray("indizi").size());
    }

    @Test
    @DisplayName("TC10 - GameState converted to JSON and back is unchanged")
    void tc10_jsonRoundTrip_returnsSameValues() {
        // arrange
        GameState original = new GameState.Builder()
                .posizione(new Vector3f(1.5f, 0f, -2f))
                .inventario(List.of("torcia"))
                .capitolo(4)
                .indizi(List.of("diario", "foto"))
                .build();

        // act
        GameState copy = gson.fromJson(gson.toJson(original), GameState.class);

        // assert
        assertEquals(original.getPosizione(), copy.getPosizione());
        assertEquals(original.getInventario(), copy.getInventario());
        assertEquals(original.getCapitolo(), copy.getCapitolo());
        assertEquals(original.getIndizi(), copy.getIndizi());
    }

    // ---------- Area ----------

    @Test
    @DisplayName("TC11 - the default area is OPEN_WORLD")
    void tc11_build_defaultAreaIsOpenWorld() {
        // act
        GameState state = new GameState.Builder().build();

        // assert
        assertEquals(Area.OPEN_WORLD, state.getArea());
    }

    @Test
    @DisplayName("TC12 - the area is stored in the JSON as a string and read back unchanged")
    void tc12_area_isStoredAsString() {
        // arrange
        GameState original = new GameState.Builder().area(Area.LABORATORY).build();

        // act
        JsonObject json = gson.toJsonTree(original).getAsJsonObject();
        GameState copy = gson.fromJson(json, GameState.class);

        // assert
        assertEquals("LABORATORY", json.get("area").getAsString());
        assertEquals(Area.LABORATORY, copy.getArea());
    }

    @Test
    @DisplayName("TC13 - a null area is rejected")
    void tc13_area_rejectsNull() {
        // arrange
        GameState.Builder builder = new GameState.Builder();

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> builder.area(null));
    }

    // ---------- Collected objects ----------

    @Test
    @DisplayName("TC14 - the collected objects start empty, are stored in the JSON and reject null")
    void tc14_raccolti_defaultJsonAndNull() {
        // arrange
        List<String> keys = List.of("OPEN_WORLD/case_1", "LABORATORY/clue_1");
        GameState.Builder builder = new GameState.Builder();

        // act
        GameState initial = builder.build();
        JsonObject json = gson.toJsonTree(builder.raccolti(keys).build()).getAsJsonObject();
        GameState copy = gson.fromJson(json, GameState.class);

        // assert
        assertEquals(List.of(), initial.getRaccolti());
        assertEquals(gson.toJsonTree(keys), json.get("raccolti"));
        assertEquals(keys, copy.getRaccolti());
        assertThrows(IllegalArgumentException.class, () -> builder.raccolti(null));
    }
}
