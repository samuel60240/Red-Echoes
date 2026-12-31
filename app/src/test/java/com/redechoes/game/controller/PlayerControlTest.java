package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.bullet.control.BetterCharacterControl;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;
import com.redechoes.game.view.PlayerCamera;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class PlayerControlTest {

    private static final float TPF = 1f / 60f;
    private static final float TOLERANCE = 0.001f;
    private static final float WALK_SPEED = 4f;
    private static final float MAX_PITCH_DEGREES = 85f;

    private Camera camera;
    private GameSession session;
    private BetterCharacterControl character;
    private PlayerControl control;
    private Node player;

    @BeforeEach
    void setUp() {
        camera = new Camera(640, 480);
        session = new GameSession(new GameState.Builder().build());
        character = new BetterCharacterControl(0.4f, 1.8f, 80f);
        control = new PlayerControl(character, new PlayerCamera(camera), session);
        player = new Node("player");
        player.addControl(character);
        player.addControl(control);
    }

    private void press(GameAction action) {
        control.onAction(action.name(), true, TPF);
    }

    private void look(GameAction action, float amount) {
        control.onAnalog(action.name(), amount, TPF);
    }

    /** Runs one frame and returns the velocity given to the physics. */
    private Vector3f walkVelocity() {
        player.updateLogicalState(TPF);
        return character.getWalkDirection();
    }

    private float cameraPitchDegrees() {
        return FastMath.asin(camera.getDirection().y) * FastMath.RAD_TO_DEG;
    }

    private void assertVector(Vector3f expected, Vector3f actual) {
        assertTrue(expected.isSimilar(actual, TOLERANCE), "expected " + expected + " but was " + actual);
    }

    // ---------- Movement ----------

    @Test
    @DisplayName("TC01 - moving forward walks towards -Z at walking speed")
    void tc01_forward_walksAtWalkSpeed() {
        // act
        press(GameAction.MOVE_FORWARD);

        // assert
        assertVector(new Vector3f(0f, 0f, -WALK_SPEED), walkVelocity());
    }

    @Test
    @DisplayName("TC02 - walking diagonally is not faster")
    void tc02_diagonal_keepsWalkSpeed() {
        // act
        press(GameAction.MOVE_FORWARD);
        press(GameAction.MOVE_RIGHT);

        // assert
        Vector3f velocity = walkVelocity();
        assertEquals(WALK_SPEED, velocity.length(), TOLERANCE);
        assertTrue(velocity.x > 0f);
        assertTrue(velocity.z < 0f);
    }

    @Test
    @DisplayName("TC03 - opposite keys cancel each other")
    void tc03_oppositeKeys_cancelOut() {
        // arrange
        press(GameAction.MOVE_FORWARD);
        assertEquals(WALK_SPEED, walkVelocity().length(), TOLERANCE);

        // act
        press(GameAction.MOVE_BACKWARD);

        // assert
        assertVector(Vector3f.ZERO, walkVelocity());
    }

    @Test
    @DisplayName("TC04 - the player walks where the camera looks")
    void tc04_forward_followsLookDirection() {
        // arrange
        look(GameAction.LOOK_LEFT, 0.5f);

        // act
        press(GameAction.MOVE_FORWARD);

        // assert
        Vector3f velocity = walkVelocity();
        assertTrue(velocity.x < 0f);
        assertVector(camera.getDirection().mult(WALK_SPEED), velocity);
    }

    @Test
    @DisplayName("TC05 - looking up or down does not change the speed")
    void tc05_pitch_doesNotChangeSpeed() {
        // arrange
        look(GameAction.LOOK_UP, 0.5f);

        // act
        press(GameAction.MOVE_FORWARD);

        // assert
        assertVector(new Vector3f(0f, 0f, -WALK_SPEED), walkVelocity());
        assertTrue(camera.getDirection().y > 0f);
    }

    // ---------- Look ----------

    @Test
    @DisplayName("TC06 - the pitch stops at the limit in both directions")
    void tc06_pitch_isLimited() {
        // act + assert
        look(GameAction.LOOK_UP, 1000f);
        player.updateLogicalState(TPF);
        assertEquals(MAX_PITCH_DEGREES, cameraPitchDegrees(), 0.1f);

        look(GameAction.LOOK_DOWN, 1000f);
        player.updateLogicalState(TPF);
        assertEquals(-MAX_PITCH_DEGREES, cameraPitchDegrees(), 0.1f);
    }

    // ---------- Update ----------

    @Test
    @DisplayName("TC07 - the velocity does not depend on the frame time")
    void tc07_velocity_doesNotDependOnTpf() {
        // arrange
        press(GameAction.MOVE_FORWARD);

        // act + assert
        for (float tpf : new float[] {0.001f, 0.1f}) {
            player.updateLogicalState(tpf);
            assertEquals(WALK_SPEED, character.getWalkDirection().length(), TOLERANCE);
        }
    }

    @Test
    @DisplayName("TC08 - every update copies the position to the session and the camera")
    void tc08_update_copiesPosition() {
        // arrange
        character.warp(new Vector3f(3f, 1f, -2f));

        // act
        player.updateLogicalState(TPF);

        // assert
        assertVector(new Vector3f(3f, 1f, -2f), session.getPosition());
        assertVector(new Vector3f(3f, 2.7f, -2f), camera.getLocation());
    }

    @Test
    @DisplayName("TC09 - stop releases the pressed keys")
    void tc09_stop_releasesKeys() {
        // arrange
        press(GameAction.MOVE_FORWARD);
        assertEquals(WALK_SPEED, walkVelocity().length(), TOLERANCE);

        // act
        control.stop();

        // assert
        assertVector(Vector3f.ZERO, walkVelocity());
    }

    @Test
    @DisplayName("TC10 - the mouse is ignored while the control is disabled")
    void tc10_disabled_ignoresMouse() {
        // arrange
        control.setEnabled(false);
        look(GameAction.LOOK_LEFT, 0.5f);

        // act
        control.setEnabled(true);
        player.updateLogicalState(TPF);

        // assert
        assertVector(new Vector3f(0f, 0f, -1f), camera.getDirection());
    }

    @Test
    @DisplayName("TC11 - the mouse rotation does not depend on the frame time")
    void tc11_mouseRotation_doesNotDependOnTpf() {
        // act: the same mouse movement, left in a short frame and right in a long one
        control.onAnalog(GameAction.LOOK_LEFT.name(), 0.5f, 0.001f);
        player.updateLogicalState(0.001f);
        Vector3f turnedLeft = camera.getDirection();
        control.onAnalog(GameAction.LOOK_RIGHT.name(), 0.5f, 0.1f);
        player.updateLogicalState(0.1f);

        // assert: the two rotations are equal, so the camera looks forward again
        assertTrue(turnedLeft.x < -0.1f, "the camera did not turn: " + turnedLeft);
        assertVector(new Vector3f(0f, 0f, -1f), camera.getDirection());
    }

    // ---------- Area change ----------

    @Test
    @DisplayName("TC12 - moveTo moves the player, the session and the camera")
    void tc12_moveTo_movesEverything() {
        // act
        control.moveTo(new Vector3f(3f, 1f, -2f));
        player.updateLogicalState(TPF);

        // assert
        assertVector(new Vector3f(3f, 1f, -2f), player.getLocalTranslation());
        assertVector(new Vector3f(3f, 1f, -2f), session.getPosition());
        assertVector(new Vector3f(3f, 2.7f, -2f), camera.getLocation());
    }

    @Test
    @DisplayName("TC13 - turnTo receives radians and looks that way, horizontally")
    void tc13_turnTo_turnsCamera() {
        // arrange
        look(GameAction.LOOK_UP, 0.5f);

        // act
        control.turnTo(FastMath.HALF_PI);
        player.updateLogicalState(TPF);

        // assert
        assertVector(new Vector3f(-1f, 0f, 0f), camera.getDirection());
    }
}
