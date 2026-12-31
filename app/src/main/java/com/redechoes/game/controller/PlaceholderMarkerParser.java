package com.redechoes.game.controller;

import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * PLACEHOLDER NOTATION, not the final one: when the real notation arrives, only this class changes.
 *
 * <p>The marker is in the user data of the object: marker_type ("door" or "arrival"), marker_id,
 * and marker_&lt;name&gt; for each parameter. An object without marker_type is not marked.
 */
public class PlaceholderMarkerParser implements MarkerParser {

    private static final Logger LOGGER = Logger.getLogger(PlaceholderMarkerParser.class.getName());

    private static final String PREFIX = "marker_";
    private static final String TYPE_KEY = PREFIX + "type";
    private static final String ID_KEY = PREFIX + "id";
    private static final Map<String, MarkerType> TYPES = Map.of(
            "door", MarkerType.DOOR,
            "arrival", MarkerType.ARRIVAL,
            "equipment", MarkerType.EQUIPMENT,
            "clue", MarkerType.CLUE);

    @Override
    public Optional<MarkerInfo> parse(String name, Map<String, Object> userData) {
        Object typeName = userData.get(TYPE_KEY);
        if (typeName == null) {
            return Optional.empty();
        }
        MarkerType type = TYPES.get(typeName.toString());
        if (type == null) {
            LOGGER.warning("Marker ignored, unknown type \"" + typeName + "\" on object: " + name);
            return Optional.empty();
        }
        Object id = userData.get(ID_KEY);
        if (id == null || id.toString().isBlank()) {
            LOGGER.warning("Marker ignored, missing id on object: " + name);
            return Optional.empty();
        }
        return Optional.of(new MarkerInfo(type, id.toString(), readParams(userData)));
    }

    /** Writes the marker in this notation, for the placeholder areas built in the code. */
    public Map<String, Object> toUserData(MarkerInfo marker) {
        Map<String, Object> userData = new HashMap<>();
        marker.params().forEach((name, value) -> userData.put(PREFIX + name, value));
        TYPES.forEach((typeName, type) -> {
            if (type == marker.type()) {
                userData.put(TYPE_KEY, typeName);
            }
        });
        userData.put(ID_KEY, marker.id());
        return userData;
    }

    private Map<String, String> readParams(Map<String, Object> userData) {
        Map<String, String> params = new HashMap<>();
        userData.forEach((key, value) -> {
            if (key.startsWith(PREFIX) && !key.equals(TYPE_KEY) && !key.equals(ID_KEY)) {
                params.put(key.substring(PREFIX.length()), value.toString());
            }
        });
        return params;
    }
}
