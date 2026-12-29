package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class MapScannerTest {

    /** Fake notation: these tests must not depend on the real one. */
    private static final MarkerParser FAKE_PARSER = (name, userData) ->
            Optional.ofNullable((String) userData.get("test-id")).map(MapScannerTest::marker);

    private MapScanner scanner;
    private Node area;

    @BeforeEach
    void setUp() {
        scanner = new MapScanner(FAKE_PARSER);
        area = new Node("area");
        area.attachChild(new Node("Rock"));
    }

    private static MarkerInfo marker(String id) {
        return new MarkerInfo(MarkerType.DOOR, id, Map.of());
    }

    private Node addMarked(Node parent, String id) {
        Node object = new Node("object");
        object.setUserData("test-id", id);
        parent.attachChild(object);
        return object;
    }

    @Test
    @DisplayName("TC01 - marked objects are found at any depth, each with its own object")
    void tc01_scan_findsMarkedObjects() {
        // arrange
        Node house = new Node("house");
        Node room = new Node("room");
        area.attachChild(house);
        house.attachChild(room);
        Node first = addMarked(area, "first");
        Node deep = addMarked(room, "deep");

        // act
        Map<MarkerInfo, Spatial> found = scanner.scan(area);

        // assert
        assertEquals(2, found.size());
        assertSame(first, found.get(marker("first")));
        assertSame(deep, found.get(marker("deep")));
    }

    @Test
    @DisplayName("TC02 - an area without markers gives an empty result")
    void tc02_scan_withoutMarkers() {
        // act + assert
        assertTrue(scanner.scan(area).isEmpty());
    }

    @Test
    @DisplayName("TC03 - a wrong marker does not hide the other ones")
    void tc03_scan_skipsWrongMarker() {
        // arrange
        Node wrong = new Node("wrong");
        wrong.setUserData("test-wrong", "value");
        area.attachChild(wrong);
        Node inside = addMarked(wrong, "inside");
        Node after = addMarked(area, "after");

        // act
        Map<MarkerInfo, Spatial> found = scanner.scan(area);

        // assert
        assertEquals(2, found.size());
        assertSame(inside, found.get(marker("inside")));
        assertSame(after, found.get(marker("after")));
    }

    @Test
    @DisplayName("TC04 - for a duplicate id the first object is used, with a warning")
    void tc04_scan_keepsFirstDuplicate() {
        // arrange: same id, but another type and other parameters
        MarkerParser parser = (name, userData) -> switch (name) {
            case "one" -> Optional.of(marker("same"));
            case "two" -> Optional.of(new MarkerInfo(MarkerType.ARRIVAL, "same", Map.of("yaw", "90")));
            default -> Optional.empty();
        };
        Node one = new Node("one");
        area.attachChild(one);
        area.attachChild(new Node("two"));
        RecordingLog log = new RecordingLog(MapScanner.class);

        // act
        Map<MarkerInfo, Spatial> found;
        try {
            found = new MapScanner(parser).scan(area);
        } finally {
            log.close();
        }

        // assert
        assertEquals(1, found.size());
        assertSame(one, found.get(marker("same")));
        assertEquals(1, log.warnings.size());
    }
}
