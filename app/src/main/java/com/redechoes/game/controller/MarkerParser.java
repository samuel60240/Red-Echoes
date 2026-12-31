package com.redechoes.game.controller;

import com.redechoes.game.model.MarkerInfo;

import java.util.Map;
import java.util.Optional;

/** Reads the notation that marks the objects of the map. */
public interface MarkerParser {

    /** Returns an empty result if the object is not marked, or if its marker is not valid. */
    Optional<MarkerInfo> parse(String name, Map<String, Object> userData);
}
