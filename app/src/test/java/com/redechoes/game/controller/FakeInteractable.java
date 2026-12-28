package com.redechoes.game.controller;

import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;
import com.redechoes.game.model.GameSession;

import java.util.ArrayList;
import java.util.List;

/** Object for tests that remembers every time it is used. */
class FakeInteractable extends AbstractControl implements Interactable {

    static final String PROMPT = "Usa";

    final List<GameSession> uses = new ArrayList<>();

    @Override
    public String getPrompt() {
        return PROMPT;
    }

    @Override
    public void interact(GameSession session) {
        uses.add(session);
    }

    @Override
    protected void controlUpdate(float tpf) {
        // No behaviour
    }

    @Override
    protected void controlRender(RenderManager renderManager, ViewPort viewPort) {
        // Nothing to render
    }
}
