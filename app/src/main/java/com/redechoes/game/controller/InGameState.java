package com.redechoes.game.controller;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.view.WorldView;

/** Active while a game is being played. It starts disabled and is enabled by {@link #startGame}. */
public class InGameState extends BaseAppState {

    /** Height of the camera above the saved position, in metres. */
    private static final float EYE_HEIGHT = 1.7f;

    private final WorldView worldView;
    private GameSession session;

    public InGameState(WorldView worldView) {
        this.worldView = worldView;
        setEnabled(false);
    }

    public void startGame(GameSession newSession) {
        worldView.showArea(newSession.getArea());
        session = newSession;
        setEnabled(true);
    }

    public GameSession getSession() {
        return session;
    }

    @Override
    protected void initialize(Application app) {
        // Nothing to prepare: the area is built when a game starts
    }

    @Override
    protected void cleanup(Application app) {
        // Nothing to release: onDisable() already removes the area
    }

    /** Temporary camera placement, until the player is added. */
    @Override
    protected void onEnable() {
        Camera camera = getApplication().getCamera();
        camera.setLocation(session.getPosition().add(0f, EYE_HEIGHT, 0f));
        camera.lookAtDirection(new Vector3f(0f, 0f, -1f), Vector3f.UNIT_Y);
    }

    @Override
    protected void onDisable() {
        worldView.clear();
    }
}
