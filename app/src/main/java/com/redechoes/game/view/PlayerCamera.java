package com.redechoes.game.view;

import com.jme3.math.FastMath;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

/** First-person camera, placed at the eyes of the player. */
public class PlayerCamera {

    /** Height of the eyes above the feet, in metres. */
    private static final float EYE_HEIGHT = 1.7f;

    private final Camera camera;

    public PlayerCamera(Camera camera) {
        this.camera = camera;
    }

    /**
     * Places the camera above the feet. The angles are in radians: positive yaw turns left,
     * positive pitch looks up. With both at zero the camera looks towards -Z.
     */
    public void place(Vector3f feet, float yaw, float pitch) {
        float horizontal = FastMath.cos(pitch);
        Vector3f direction = new Vector3f(
                -FastMath.sin(yaw) * horizontal, FastMath.sin(pitch), -FastMath.cos(yaw) * horizontal);
        camera.setLocation(feet.add(0f, EYE_HEIGHT, 0f));
        camera.lookAtDirection(direction, Vector3f.UNIT_Y);
    }

    /** Ray from the eyes in the direction of the view, without a limit. */
    public Ray getViewRay() {
        return new Ray(camera.getLocation(), camera.getDirection());
    }
}
