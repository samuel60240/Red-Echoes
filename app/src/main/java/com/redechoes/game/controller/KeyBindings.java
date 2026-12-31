package com.redechoes.game.controller;

import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.KeyNames;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.input.controls.Trigger;

import java.util.EnumMap;
import java.util.Map;

/** The only place that links the game actions to keys and mouse. */
public class KeyBindings {

    private final Map<GameAction, Trigger> triggers = new EnumMap<>(GameAction.class);

    public KeyBindings() {
        triggers.put(GameAction.MOVE_FORWARD, new KeyTrigger(KeyInput.KEY_W));
        triggers.put(GameAction.MOVE_BACKWARD, new KeyTrigger(KeyInput.KEY_S));
        triggers.put(GameAction.MOVE_LEFT, new KeyTrigger(KeyInput.KEY_A));
        triggers.put(GameAction.MOVE_RIGHT, new KeyTrigger(KeyInput.KEY_D));
        triggers.put(GameAction.LOOK_LEFT, new MouseAxisTrigger(MouseInput.AXIS_X, true));
        triggers.put(GameAction.LOOK_RIGHT, new MouseAxisTrigger(MouseInput.AXIS_X, false));
        triggers.put(GameAction.LOOK_UP, new MouseAxisTrigger(MouseInput.AXIS_Y, false));
        triggers.put(GameAction.LOOK_DOWN, new MouseAxisTrigger(MouseInput.AXIS_Y, true));
        triggers.put(GameAction.INTERACT, new KeyTrigger(KeyInput.KEY_E));
        triggers.put(GameAction.PAUSE, new KeyTrigger(KeyInput.KEY_ESCAPE));
    }

    /** Name of the key to show to the player, for example "E". */
    public String getKeyName(GameAction action) {
        Trigger trigger = triggers.get(action);
        return trigger instanceof KeyTrigger key ? KeyNames.getName(key.getKeyCode()) : trigger.getName();
    }

    public void enable(InputManager input) {
        triggers.forEach((action, trigger) -> input.addMapping(action.name(), trigger));
    }

    /** Removes the mappings and, with them, the listeners registered on the actions. */
    public void disable(InputManager input) {
        for (GameAction action : triggers.keySet()) {
            if (input.hasMapping(action.name())) {
                input.deleteMapping(action.name());
            }
        }
    }
}
