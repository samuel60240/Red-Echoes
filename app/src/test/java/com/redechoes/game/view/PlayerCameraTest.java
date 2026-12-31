package com.redechoes.game.view;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.math.FastMath;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class PlayerCameraTest {

    private static final float TOLERANCE = 0.001f;

    private Camera camera;
    private PlayerCamera playerCamera;

    @BeforeEach
    void setUp() {
        camera = new Camera(640, 480);
        playerCamera = new PlayerCamera(camera);
    }

    private void assertVector(Vector3f expected, Vector3f actual) {
        assertTrue(expected.isSimilar(actual, TOLERANCE), "expected " + expected + " but was " + actual);
    }

    @Test
    @DisplayName("TC01 - the camera is at eye height above the feet")
    void tc01_place_putsCameraAtEyeHeight() {
        // act
        playerCamera.place(new Vector3f(3f, 1f, -2f), 0f, 0f);

        // assert
        assertVector(new Vector3f(3f, 2.7f, -2f), camera.getLocation());
    }

    @Test
    @DisplayName("TC02 - without rotation the camera looks forward (-Z)")
    void tc02_place_looksForward() {
        // act
        playerCamera.place(new Vector3f(), 0f, 0f);

        // assert
        assertVector(new Vector3f(0f, 0f, -1f), camera.getDirection());
    }

    @Test
    @DisplayName("TC03 - positive yaw turns left and positive pitch looks up")
    void tc03_place_appliesYawAndPitch() {
        // act + assert
        playerCamera.place(new Vector3f(), FastMath.HALF_PI, 0f);
        assertVector(new Vector3f(-1f, 0f, 0f), camera.getDirection());

        playerCamera.place(new Vector3f(), 0f, FastMath.QUARTER_PI);
        float half = FastMath.sqrt(0.5f);
        assertVector(new Vector3f(0f, half, -half), camera.getDirection());
    }

    @Test
    @DisplayName("TC04 - the view ray starts at the eyes and follows the view")
    void tc04_getViewRay_followsTheView() {
        // arrange
        playerCamera.place(new Vector3f(3f, 1f, -2f), FastMath.HALF_PI, 0f);

        // act
        Ray ray = playerCamera.getViewRay();

        // assert
        assertVector(new Vector3f(3f, 2.7f, -2f), ray.getOrigin());
        assertVector(new Vector3f(-1f, 0f, 0f), ray.getDirection());
    }
}
