package com.redechoes.game.controller;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.Ray;
import com.jme3.scene.Spatial;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.view.HudState;
import com.redechoes.game.view.HudTexts;
import com.redechoes.game.view.PlayerCamera;
import com.redechoes.game.view.WorldView;

import java.util.Optional;

/** Finds the object in front of the player and uses it. While it is disabled the HUD is hidden too. */
public class InteractionState extends BaseAppState {

    /** How far the player can reach, in metres from the eyes. */
    private static final float MAX_DISTANCE = 2.5f;

    private final WorldView worldView;
    private final PlayerCamera camera;
    private final HudState hud;
    private final KeyBindings keys;
    private GameSession session;

    /** The HUD must be attached to the same state manager, before this state. */
    public InteractionState(WorldView worldView, PlayerCamera camera, HudState hud, KeyBindings keys) {
        this.worldView = worldView;
        this.camera = camera;
        this.hud = hud;
        this.keys = keys;
        setEnabled(false);
    }

    /** Starts a new game, without the texts of the previous one. */
    public void start(GameSession newSession) {
        session = newSession;
        hud.clear();
        setEnabled(true);
    }

    /** Uses the object in front of the player, if there is one. */
    public void interact() {
        if (isEnabled()) {
            findTarget().ifPresent(target -> target.interact(session));
        }
    }

    @Override
    public void update(float tpf) {
        findTarget().ifPresentOrElse(
                target -> hud.showPrompt(
                        HudTexts.pressKey(keys.getKeyName(GameAction.INTERACT), target.getPrompt())),
                hud::hidePrompt);
    }

    @Override
    protected void initialize(Application app) {
        // Nothing to prepare: the game calls start()
    }

    @Override
    protected void cleanup(Application app) {
        // Nothing to release: onDisable() already hides the HUD
    }

    @Override
    protected void onEnable() {
        hud.setEnabled(true);
    }

    @Override
    protected void onDisable() {
        hud.setEnabled(false);
    }

    private Optional<Interactable> findTarget() {
        Ray ray = camera.getViewRay();
        ray.setLimit(MAX_DISTANCE);
        return worldView.findObject(ray).flatMap(InteractionState::findInteractable);
    }

    /** The ray hits a single geometry, but the behaviour can be on one of its parents. */
    private static Optional<Interactable> findInteractable(Spatial object) {
        for (Spatial current = object; current != null; current = current.getParent()) {
            Interactable interactable = current.getControl(Interactable.class);
            if (interactable != null) {
                return Optional.of(interactable);
            }
        }
        return Optional.empty();
    }
}
