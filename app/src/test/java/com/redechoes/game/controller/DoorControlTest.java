package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class DoorControlTest {

    private final List<String> requests = new ArrayList<>();

    private DoorControl door(Map<String, String> params) {
        return new DoorControl(new MarkerInfo(MarkerType.DOOR, "porta_1", params),
                (Area area, String arrivalId) -> requests.add(area + " " + arrivalId));
    }

    @Test
    @DisplayName("TC01 - using the door asks for the area and the arrival point of the marker")
    void tc01_interact_requestsAreaChange() {
        // arrange
        DoorControl door = door(Map.of("area", "LABORATORY", "arrival", "ingresso"));
        assertTrue(requests.isEmpty());

        // act
        door.interact(new GameSession(new GameState.Builder().build()));

        // assert
        assertEquals(List.of("LABORATORY ingresso"), requests);
    }

    @Test
    @DisplayName("TC02 - an unknown area or a missing parameter is rejected")
    void tc02_constructor_rejectsWrongParameters() {
        // act + assert
        for (Map<String, String> params : List.of(
                Map.<String, String>of(),
                Map.of("area", "LABORATORY"),
                Map.of("arrival", "ingresso"),
                Map.of("area", "UNKNOWN", "arrival", "ingresso"))) {
            assertThrows(IllegalArgumentException.class, () -> door(params), params.toString());
        }
    }

    @Test
    @DisplayName("TC03 - the prompt comes from the marker, or from the type")
    void tc03_getPrompt_fromMarkerOrType() {
        // arrange
        DoorControl withPrompt = door(Map.of(
                "area", "LABORATORY", "arrival", "ingresso", "prompt", "Entra nel laboratorio"));
        DoorControl withoutPrompt = door(Map.of("area", "LABORATORY", "arrival", "ingresso"));

        // act + assert
        assertEquals("Entra nel laboratorio", withPrompt.getPrompt());
        assertEquals("Apri la porta", withoutPrompt.getPrompt());
    }
}
