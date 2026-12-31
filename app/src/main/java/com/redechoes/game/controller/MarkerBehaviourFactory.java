package com.redechoes.game.controller;

import com.jme3.scene.Spatial;
import com.jme3.scene.control.Control;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.logging.Logger;

/** Gives each marked object the control registered for its type. */
public class MarkerBehaviourFactory {

    private static final Logger LOGGER = Logger.getLogger(MarkerBehaviourFactory.class.getName());

    private final Map<MarkerType, Function<MarkerInfo, Control>> creators = new EnumMap<>(MarkerType.class);

    /** The creator throws IllegalArgumentException if the parameters of the marker are wrong. */
    public void register(MarkerType type, Function<MarkerInfo, Control> creator) {
        creators.put(type, creator);
    }

    /** Does nothing for a type without a creator. */
    public void attach(MarkerInfo marker, Spatial object) {
        Function<MarkerInfo, Control> creator = creators.get(marker.type());
        if (creator == null) {
            return;
        }
        try {
            object.addControl(creator.apply(marker));
        } catch (IllegalArgumentException e) {
            LOGGER.warning("No behaviour for marker \"" + marker.id() + "\": " + e.getMessage());
        }
    }
}
