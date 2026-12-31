package com.redechoes.game.controller;

import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.view.HudTexts;

import java.util.function.BiConsumer;

/** Door that leads to an arrival point of another area. */
public class DoorControl extends AbstractControl implements Interactable {

    private final MarkerInfo marker;
    private final Area area;
    private final String arrivalId;
    private final BiConsumer<Area, String> changeArea;

    /** Throws IllegalArgumentException if the parameters "area" or "arrival" are missing or wrong. */
    public DoorControl(MarkerInfo marker, BiConsumer<Area, String> changeArea) {
        this.marker = marker;
        this.area = Area.valueOf(requiredParam(marker, "area"));
        this.arrivalId = requiredParam(marker, "arrival");
        this.changeArea = changeArea;
    }

    @Override
    public String getPrompt() {
        return HudTexts.prompt(marker);
    }

    @Override
    public void interact(GameSession session) {
        changeArea.accept(area, arrivalId);
    }

    @Override
    protected void controlUpdate(float tpf) {
        // The door does nothing by itself
    }

    @Override
    protected void controlRender(RenderManager renderManager, ViewPort viewPort) {
        // Nothing to render
    }

    private static String requiredParam(MarkerInfo marker, String name) {
        String value = marker.params().get(name);
        if (value == null) {
            throw new IllegalArgumentException("missing parameter \"" + name + "\"");
        }
        return value;
    }
}
