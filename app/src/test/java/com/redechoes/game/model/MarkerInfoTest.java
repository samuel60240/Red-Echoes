package com.redechoes.game.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class MarkerInfoTest {

    @Test
    @DisplayName("TC01 - the key contains the area and the id")
    void tc01_key_containsAreaAndId() {
        // arrange
        MarkerInfo marker = new MarkerInfo(MarkerType.DOOR, "porta_1", Map.of());

        // act + assert
        assertEquals("LABORATORY/porta_1", marker.key(Area.LABORATORY));
    }

    @Test
    @DisplayName("TC02 - the same id in two areas has two different keys")
    void tc02_key_isDifferentInEachArea() {
        // arrange
        MarkerInfo marker = new MarkerInfo(MarkerType.DOOR, "porta_1", Map.of());

        // act + assert
        assertNotEquals(marker.key(Area.OPEN_WORLD), marker.key(Area.LABORATORY));
    }

    @Test
    @DisplayName("TC03 - changing the map passed in does not change the parameters")
    void tc03_params_areCopied() {
        // arrange
        Map<String, String> params = new HashMap<>(Map.of("area", "LABORATORY"));
        MarkerInfo marker = new MarkerInfo(MarkerType.DOOR, "porta_1", params);

        // act
        params.put("area", "OPEN_WORLD");

        // assert
        assertEquals(Map.of("area", "LABORATORY"), marker.params());
    }
}
