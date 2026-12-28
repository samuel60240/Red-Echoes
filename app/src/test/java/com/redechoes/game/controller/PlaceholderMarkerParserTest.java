package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * PLACEHOLDER NOTATION: marker_type, marker_id and marker_&lt;name&gt; are temporary.
 * When the real notation arrives, these tests change together with PlaceholderMarkerParser.
 */
public class PlaceholderMarkerParserTest {

    private PlaceholderMarkerParser parser;
    private RecordingLog log;

    @BeforeEach
    void setUp() {
        parser = new PlaceholderMarkerParser();
        log = new RecordingLog(PlaceholderMarkerParser.class);
    }

    @AfterEach
    void tearDown() {
        log.close();
    }

    @Test
    @DisplayName("TC01 - a door is read with its parameters")
    void tc01_parse_readsDoor() {
        // act
        Optional<MarkerInfo> marker = parser.parse("Cube.003", Map.of(
                "marker_type", "door", "marker_id", "porta_1",
                "marker_area", "LABORATORY", "marker_arrival", "ingresso", "other", "ignored"));

        // assert
        assertEquals(Optional.of(new MarkerInfo(MarkerType.DOOR, "porta_1",
                Map.of("area", "LABORATORY", "arrival", "ingresso"))), marker);
    }

    @Test
    @DisplayName("TC02 - an arrival point without parameters is read")
    void tc02_parse_readsArrival() {
        // act
        Optional<MarkerInfo> marker = parser.parse("Empty",
                Map.of("marker_type", "arrival", "marker_id", "ingresso"));

        // assert
        assertEquals(Optional.of(new MarkerInfo(MarkerType.ARRIVAL, "ingresso", Map.of())), marker);
    }

    @Test
    @DisplayName("TC03 - an object that is not marked gives no marker and no warning")
    void tc03_parse_ignoresUnmarkedObject() {
        // act + assert
        assertTrue(parser.parse("Rock", Map.of()).isEmpty());
        assertTrue(parser.parse("Rock", Map.of("other", "value")).isEmpty());
        assertTrue(log.warnings.isEmpty());
    }

    @Test
    @DisplayName("TC04 - a missing or blank id gives no marker and a warning")
    void tc04_parse_warnsAboutMissingId() {
        // act + assert
        assertTrue(parser.parse("Door", Map.of("marker_type", "door")).isEmpty());
        assertEquals(1, log.warnings.size());
        assertTrue(parser.parse("Door", Map.of("marker_type", "door", "marker_id", " ")).isEmpty());
        assertEquals(2, log.warnings.size());
    }

    @Test
    @DisplayName("TC05 - an unknown type gives no marker and a warning")
    void tc05_parse_warnsAboutUnknownType() {
        // act
        Optional<MarkerInfo> marker = parser.parse("Thing",
                Map.of("marker_type", "unknown", "marker_id", "thing_1"));

        // assert
        assertTrue(marker.isEmpty());
        assertEquals(1, log.warnings.size());
    }

    @Test
    @DisplayName("TC06 - the user data written for a marker is read back unchanged")
    void tc06_toUserData_isReadBack() {
        for (MarkerInfo marker : List.of(
                new MarkerInfo(MarkerType.DOOR, "porta_1", Map.of("area", "LABORATORY", "arrival", "ingresso")),
                new MarkerInfo(MarkerType.ARRIVAL, "ingresso", Map.of("yaw", "90")))) {
            // act
            Map<String, Object> userData = parser.toUserData(marker);

            // assert
            assertEquals(Optional.of(marker), parser.parse("Object", userData));
        }
    }

    @Test
    @DisplayName("TC07 - equipment and clues are read and written")
    void tc07_collectibles_areReadAndWritten() {
        for (Map.Entry<String, MarkerType> type : Map.of(
                "equipment", MarkerType.EQUIPMENT, "clue", MarkerType.CLUE).entrySet()) {
            // arrange
            Map<String, Object> userData = Map.of(
                    "marker_type", type.getKey(), "marker_id", "object_1", "marker_item", "scanner");
            MarkerInfo marker = new MarkerInfo(type.getValue(), "object_1", Map.of("item", "scanner"));

            // act + assert
            assertEquals(Optional.of(marker), parser.parse("Object", userData));
            assertEquals(userData, parser.toUserData(marker));
        }
    }
}
