package com.redechoes.game.controller;

import com.jme3.bullet.control.BetterCharacterControl;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.view.PlayerCamera;

import java.util.EnumSet;
import java.util.Set;

/**
 * Turns the player input into movement, then updates the session and the camera.
 * Add it to the player node after the BetterCharacterControl, which moves the node.
 */
public class PlayerControl extends AbstractControl implements ActionListener, AnalogListener {

    /** Metres per second. */
    private static final float WALK_SPEED = 4f;
    private static final float MAX_PITCH = 85f * FastMath.DEG_TO_RAD;

    /** Radians for each unit of mouse movement (jME: 1024 pixels). */
    private static final float MOUSE_SENSITIVITY = 1f;

    private final BetterCharacterControl character;
    private final PlayerCamera camera;
    private final GameSession session;
    private final Set<GameAction> pressedActions = EnumSet.noneOf(GameAction.class);

    // Radians: positive yaw turns left, positive pitch looks up
    private float yaw = 0f;
    private float pitch = 0f;

    public PlayerControl(BetterCharacterControl character, PlayerCamera camera, GameSession session) {
        this.character = character;
        this.camera = camera;
        this.session = session;
    }

    @Override
    public void onAction(String name, boolean pressed, float tpf) {
        GameAction action = GameAction.valueOf(name);
        if (pressed && isEnabled()) {
            pressedActions.add(action);
        } else {
            pressedActions.remove(action);
        }
    }

    /** For the mouse, value is already the amount of movement: it must not be multiplied by tpf. */
    @Override
    public void onAnalog(String name, float value, float tpf) {
        if (!isEnabled()) {
            return;
        }
        float angle = value * MOUSE_SENSITIVITY;
        switch (GameAction.valueOf(name)) {
            case LOOK_LEFT -> yaw += angle;
            case LOOK_RIGHT -> yaw -= angle;
            case LOOK_UP -> pitch = Math.min(pitch + angle, MAX_PITCH);
            case LOOK_DOWN -> pitch = Math.max(pitch - angle, -MAX_PITCH);
            default -> { } // the other actions are not analog
        }
    }

    /** Forgets the pressed keys. */
    public void stop() {
        pressedActions.clear();
    }

    /** Moves the player at once. Session and camera follow at the next update. */
    public void moveTo(Vector3f position) {
        character.warp(position);
    }

    /** Looks horizontally in the given direction, in radians: 0 is -Z, positive turns left. */
    public void turnTo(float newYaw) {
        yaw = newYaw;
        pitch = 0f;
    }

    @Override
    protected void controlUpdate(float tpf) {
        // A velocity, not a displacement: it must not be multiplied by tpf
        character.setWalkDirection(walkDirection().multLocal(WALK_SPEED));

        Vector3f position = spatial.getLocalTranslation();
        session.setPosition(position);
        camera.place(position, yaw, pitch);
    }

    @Override
    protected void controlRender(RenderManager renderManager, ViewPort viewPort) {
        // Nothing to render
    }

    /** Horizontal unit vector, or zero when the player is not moving. */
    private Vector3f walkDirection() {
        float forward = axis(GameAction.MOVE_FORWARD, GameAction.MOVE_BACKWARD);
        float right = axis(GameAction.MOVE_RIGHT, GameAction.MOVE_LEFT);
        float sin = FastMath.sin(yaw);
        float cos = FastMath.cos(yaw);
        return new Vector3f(-sin * forward + cos * right, 0f, -cos * forward - sin * right).normalizeLocal();
    }

    private float axis(GameAction positive, GameAction negative) {
        return (pressedActions.contains(positive) ? 1f : 0f) - (pressedActions.contains(negative) ? 1f : 0f);
    }
}
