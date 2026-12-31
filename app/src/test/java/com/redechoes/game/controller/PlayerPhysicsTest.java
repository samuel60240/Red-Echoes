package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.jme3.bounding.BoundingBox;
import com.jme3.bullet.PhysicsSpace;
import com.jme3.bullet.control.BetterCharacterControl;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.bullet.util.CollisionShapeFactory;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;
import com.redechoes.game.view.PlayerCamera;
import com.redechoes.game.view.WorldView;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Integration tests with the real physics. The simulation advances by hand, with a fixed number of
 * fixed steps: no sleep and no real time. The separate thread lets the timeout stop an endless loop.
 */
@Timeout(value = 20, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
public class PlayerPhysicsTest {

    private static final float STEP = 1f / 60f;
    private static final int STEPS_PER_SECOND = 60;
    private static final float GROUND_TOLERANCE = 0.1f;

    /** An area with its static body and a player, in their own physics space. */
    private static class World {
        final PhysicsSpace space = new PhysicsSpace(PhysicsSpace.BroadphaseType.DBVT);
        final Node player = new Node("player");
        final BetterCharacterControl character = new BetterCharacterControl(0.4f, 1.8f, 80f);
        final PlayerControl control;
        final float floorHalfSize;

        World(Area area) {
            Node rootNode = new Node("root");
            WorldView worldView = AreaFixture.newWorldView(rootNode);
            Node scene = worldView.loadArea(area);
            worldView.showArea(scene);
            rootNode.updateGeometricState();
            floorHalfSize = ((BoundingBox) scene.getChild("Floor").getWorldBound()).getZExtent();

            RigidBodyControl body = new RigidBodyControl(CollisionShapeFactory.createMeshShape(scene), 0f);
            scene.addControl(body);
            space.add(body);

            GameSession session = new GameSession(new GameState.Builder().build());
            control = new PlayerControl(character, new PlayerCamera(new Camera(640, 480)), session);
            player.addControl(character);
            player.addControl(control);
            space.add(character);
        }

        /** Runs exactly the given number of steps: 0 sub-steps means one step of the given length. */
        void run(int steps) {
            for (int i = 0; i < steps; i++) {
                player.updateLogicalState(STEP);
                space.update(STEP, 0);
            }
            player.updateLogicalState(STEP);
        }
    }

    @ParameterizedTest
    @EnumSource(Area.class)
    @DisplayName("TC01 - the player rests on the floor")
    void tc01_player_restsOnFloor(Area area) {
        // arrange
        World world = new World(area);
        world.character.warp(new Vector3f(0f, 0f, 0f));

        // act
        world.run(2 * STEPS_PER_SECOND);

        // assert
        assertEquals(0f, world.player.getLocalTranslation().y, GROUND_TOLERANCE);
        assertTrue(world.character.isOnGround());
    }

    @ParameterizedTest
    @EnumSource(Area.class)
    @DisplayName("TC02 - walking towards the border stops the player without falling")
    void tc02_border_stopsPlayer(Area area) {
        // arrange: 5 metres from the border, walking backwards (+Z) for 12 metres
        World world = new World(area);
        world.character.warp(new Vector3f(0f, 0f, world.floorHalfSize - 5f));
        world.control.onAction(GameAction.MOVE_BACKWARD.name(), true, STEP);

        // act
        world.run(3 * STEPS_PER_SECOND);

        // assert
        Vector3f position = world.player.getLocalTranslation();
        assertTrue(position.z > world.floorHalfSize - 2f, "did not reach the border: " + position);
        assertTrue(position.z < world.floorHalfSize, "went past the border: " + position);
        assertEquals(0f, position.y, GROUND_TOLERANCE);
    }
}
