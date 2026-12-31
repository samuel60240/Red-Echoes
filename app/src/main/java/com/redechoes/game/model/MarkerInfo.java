package com.redechoes.game.model;

import java.util.Map;

/** Data of a marked object of the map. The id is unique only inside its area. */
public record MarkerInfo(MarkerType type, String id, Map<String, String> params) {

    public MarkerInfo {
        params = Map.copyOf(params);
    }

    /** Identifies the object in the whole game, for example LABORATORY/porta_1. */
    public String key(Area area) {
        return area.name() + "/" + id;
    }
}
