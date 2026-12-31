package com.redechoes.game.controller;

import com.jme3.scene.control.Control;
import com.redechoes.game.model.GameSession;

/** Behaviour of an object that the player can use. */
public interface Interactable extends Control {

    /** Text that says what happens, without the key to press. */
    String getPrompt();

    void interact(GameSession session);
}
