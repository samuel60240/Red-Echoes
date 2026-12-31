package com.redechoes.game.controller;

import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.view.HudState;
import com.redechoes.game.view.HudTexts;
import com.redechoes.game.view.WorldView;

/** Object that the player collects: equipment or a clue. */
public class CollectibleControl extends AbstractControl implements Interactable {

    private final MarkerInfo marker;
    private final WorldView worldView;
    private final HudState hud;

    /** Throws IllegalArgumentException if the parameter "item" is missing or blank. */
    public CollectibleControl(MarkerInfo marker, WorldView worldView, HudState hud) {
        if (marker.params().getOrDefault("item", "").isBlank()) {
            throw new IllegalArgumentException("missing parameter \"item\"");
        }
        this.marker = marker;
        this.worldView = worldView;
        this.hud = hud;
    }

    @Override
    public String getPrompt() {
        return HudTexts.prompt(marker);
    }

    @Override
    public void interact(GameSession session) {
        session.collect(marker);
        worldView.removeObject(spatial);
        hud.showMessage(HudTexts.collected(marker.type()));
    }

    @Override
    protected void controlUpdate(float tpf) {
        // The object does nothing by itself
    }

    @Override
    protected void controlRender(RenderManager renderManager, ViewPort viewPort) {
        // Nothing to render
    }
}
