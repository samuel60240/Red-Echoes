package com.redechoes.game.controller;

import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.redechoes.game.model.MarkerInfo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/** Finds the marked objects of an area. It only reads the scene. */
public class MapScanner {

    private static final Logger LOGGER = Logger.getLogger(MapScanner.class.getName());

    private final MarkerParser parser;

    public MapScanner(MarkerParser parser) {
        this.parser = parser;
    }

    /** Returns the marked objects in scene order. For a duplicate id, only the first one is kept. */
    public Map<MarkerInfo, Spatial> scan(Node area) {
        Map<MarkerInfo, Spatial> found = new LinkedHashMap<>();
        Set<String> ids = new HashSet<>();
        area.depthFirstTraversal(object ->
                parser.parse(object.getName(), userDataOf(object)).ifPresent(marker -> {
                    if (ids.add(marker.id())) {
                        found.put(marker, object);
                    } else {
                        LOGGER.warning("Marker ignored, duplicate id \"" + marker.id()
                                + "\" on object: " + object.getName());
                    }
                }), Spatial.DFSMode.PRE_ORDER);
        return found;
    }

    private Map<String, Object> userDataOf(Spatial object) {
        Map<String, Object> userData = new HashMap<>();
        for (String key : object.getUserDataKeys()) {
            userData.put(key, object.getUserData(key));
        }
        return userData;
    }
}
