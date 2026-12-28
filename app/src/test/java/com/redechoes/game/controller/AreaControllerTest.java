package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import com.jme3.app.Application;
import com.jme3.app.state.AppStateManager;
import com.jme3.asset.DesktopAssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.control.BetterCharacterControl;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.bullet.objects.PhysicsRigidBody;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;
import com.redechoes.game.view.PlayerCamera;
import com.redechoes.game.view.WorldView;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Uses the real physics, with a fixed number of fixed steps: no sleep and no real time. */
@Timeout(value = 20, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
public class AreaControllerTest {

    private static final float STEP = 1f / 60f;
    private static final float TOLERANCE = 0.05f;
    private static final Vector3f ARRIVAL_POSITION = new Vector3f(2f, 0f, 3f);

    /** WorldView whose laboratory also contains an object with the given marker. */
    private static class TestWorldView extends WorldView {
        MarkerInfo extraMarker;
        Supplier<Spatial> extraObject = () -> new Node("extra");

        TestWorldView(Node rootNode) {
            super(rootNode, new DesktopAssetManager(true), AreaFixture.PARSER::toUserData);
        }

        @Override
        public Node loadArea(Area area) {
            Node scene = super.loadArea(area);
            if (area == Area.LABORATORY && extraMarker != null) {
                Spatial object = extraObject.get();
                AreaFixture.PARSER.toUserData(extraMarker).forEach(object::setUserData);
                object.setLocalTranslation(ARRIVAL_POSITION);
                scene.attachChild(object);
            }
            return scene;
        }
    }

    private Node rootNode;
    private TestWorldView worldView;
    private BulletAppState physics;
    private AppStateManager stateManager;
    private Camera camera;
    private GameSession session;
    private PlayerControl player;
    private Node playerNode;
    private AreaController areas;

    @BeforeEach
    void setUp() {
        rootNode = new Node("root");
        worldView = new TestWorldView(rootNode);
        physics = new BulletAppState();
        stateManager = new AppStateManager(mock(Application.class));
        stateManager.attach(physics);
        stateManager.update(0f);
        areas = AreaFixture.newAreaController(worldView, physics);

        camera = new Camera(640, 480);
        session = new GameSession(new GameState.Builder().area(Area.OPEN_WORLD).build());
        BetterCharacterControl character = new BetterCharacterControl(0.4f, 1.8f, 80f);
        player = new PlayerControl(character, new PlayerCamera(camera), session);
        playerNode = new Node("player");
        playerNode.addControl(character);
        playerNode.addControl(player);
        worldView.addPlayer(playerNode);
        physics.getPhysicsSpace().add(character);
    }

    private void run(int steps) {
        for (int i = 0; i < steps; i++) {
            stateManager.update(STEP);
            rootNode.updateLogicalState(STEP);
            stateManager.render(null);
            stateManager.postRender();
        }
    }

    private void addArrival(Map<String, String> params) {
        worldView.extraMarker = new MarkerInfo(MarkerType.ARRIVAL, "test-arrival", params);
    }

    private Spatial areaNode(String name) {
        Spatial area = rootNode.getChild(name);
        assertNotNull(area, name + " is not shown");
        return area;
    }

    private Spatial onlyDoor() {
        List<Spatial> doors = rootNode.descendantMatches(Spatial.class).stream()
                .filter(object -> object.getControl(DoorControl.class) != null)
                .toList();
        assertEquals(1, doors.size(), "doors in the area");
        return doors.get(0);
    }

    private Collection<PhysicsRigidBody> bodies() {
        return physics.getPhysicsSpace().getRigidBodyList();
    }

    private void assertNear(Vector3f expected, Vector3f actual) {
        assertTrue(expected.distance(actual) < TOLERANCE, "expected " + expected + " but was " + actual);
    }

    // ---------- Entering ----------

    @Test
    @DisplayName("TC01 - enterArea shows the area, adds its body and activates its door")
    void tc01_enterArea_preparesArea() {
        // act
        areas.enterArea(session, player);

        // assert
        Spatial area = areaNode("OpenWorld");
        assertTrue(bodies().contains(area.getControl(RigidBodyControl.class)));
        assertEquals(2, bodies().size(), "area and player");
        assertTrue(onlyDoor().hasAncestor((Node) area));
    }

    // ---------- Changing area ----------

    @Test
    @DisplayName("TC02 - changeArea removes the old area from the scene and from the physics")
    void tc02_changeArea_removesOldArea() {
        // arrange
        addArrival(Map.of());
        areas.enterArea(session, player);
        Spatial oldArea = areaNode("OpenWorld");
        RigidBodyControl oldBody = oldArea.getControl(RigidBodyControl.class);

        // act
        boolean changed = areas.changeArea(Area.LABORATORY, "test-arrival");

        // assert
        assertTrue(changed);
        assertNull(oldArea.getParent());
        assertFalse(bodies().contains(oldBody));
        assertTrue(bodies().contains(areaNode("Laboratory").getControl(RigidBodyControl.class)));
        assertEquals(2, bodies().size(), "area and player");
        assertTrue(playerNode.hasAncestor(rootNode));
    }

    @Test
    @DisplayName("TC03 - changeArea moves the player and the session to the arrival point")
    void tc03_changeArea_movesPlayer() {
        // arrange
        addArrival(Map.of());
        areas.enterArea(session, player);

        // act
        areas.changeArea(Area.LABORATORY, "test-arrival");

        // assert: area and position change together, before the next update
        assertEquals(Area.LABORATORY, session.getArea());
        assertNear(ARRIVAL_POSITION, session.getPosition());
        run(1);
        assertNear(ARRIVAL_POSITION, playerNode.getLocalTranslation());
        assertNear(ARRIVAL_POSITION, session.getPosition());
    }

    @Test
    @DisplayName("TC04 - the player looks in the direction of the arrival point")
    void tc04_changeArea_appliesYaw() {
        // arrange
        addArrival(Map.of("yaw", "180"));
        areas.enterArea(session, player);

        // act
        areas.changeArea(Area.LABORATORY, "test-arrival");
        run(1);

        // assert
        assertNear(new Vector3f(0f, 0f, 1f), camera.getDirection());
    }

    @Test
    @DisplayName("TC05 - without a valid yaw the player keeps looking in the same direction")
    void tc05_changeArea_withoutValidYaw() {
        for (Map<String, String> params : List.of(
                Map.<String, String>of(), Map.of("yaw", "left"), Map.of("yaw", "NaN"))) {
            // arrange
            setUp();
            addArrival(params);
            areas.enterArea(session, player);
            player.onAnalog(GameAction.LOOK_RIGHT.name(), 0.5f, STEP);
            run(1);
            Vector3f before = camera.getDirection();
            assertTrue(before.x > 0.1f, "the camera did not turn");
            RecordingLog log = new RecordingLog(AreaController.class);

            // act
            boolean changed;
            try {
                changed = areas.changeArea(Area.LABORATORY, "test-arrival");
            } finally {
                log.close();
            }
            run(1);

            // assert
            assertTrue(changed, params.toString());
            assertNear(before, camera.getDirection());
            assertEquals(params.isEmpty() ? 0 : 1, log.warnings.size(), params.toString());
        }
    }

    @Test
    @DisplayName("TC06 - without the arrival point nothing changes")
    void tc06_changeArea_withoutArrival() {
        // arrange: an object with the right id, but that is not an arrival point
        worldView.extraMarker = new MarkerInfo(MarkerType.DOOR, "test-arrival",
                Map.of("area", "OPEN_WORLD", "arrival", "any"));
        areas.enterArea(session, player);
        run(1);
        Spatial area = areaNode("OpenWorld");
        Vector3f position = playerNode.getLocalTranslation().clone();

        for (String arrivalId : List.of("missing", "test-arrival")) {
            RecordingLog log = new RecordingLog(AreaController.class);

            // act
            boolean changed;
            try {
                changed = areas.changeArea(Area.LABORATORY, arrivalId);
            } finally {
                log.close();
            }

            // assert
            assertFalse(changed, arrivalId);
            assertEquals(1, log.warnings.size());
            assertSame(area, areaNode("OpenWorld"));
            assertNull(rootNode.getChild("Laboratory"));
            assertTrue(bodies().contains(area.getControl(RigidBodyControl.class)));
            assertEquals(2, bodies().size(), "area and player");
            assertEquals(Area.OPEN_WORLD, session.getArea());
            assertEquals(position, playerNode.getLocalTranslation());
        }
    }

    // ---------- Leaving ----------

    @Test
    @DisplayName("TC07 - leaveArea removes the area and its body")
    void tc07_leaveArea_removesArea() {
        // arrange
        areas.enterArea(session, player);
        RigidBodyControl body = areaNode("OpenWorld").getControl(RigidBodyControl.class);
        assertTrue(bodies().contains(body));

        // act
        areas.leaveArea();

        // assert
        assertNull(rootNode.getChild("OpenWorld"));
        assertFalse(bodies().contains(body));
    }

    // ---------- Placeholder areas ----------

    @Test
    @DisplayName("TC08 - the doors of the placeholder areas lead there and back")
    void tc08_doors_leadThereAndBack() {
        // arrange
        areas.enterArea(session, player);

        for (Area destination : List.of(Area.LABORATORY, Area.OPEN_WORLD)) {
            // act
            onlyDoor().getControl(DoorControl.class).interact(session);
            run(30);

            // assert: standing near the door of the new area, with the back to it
            assertEquals(destination, session.getArea());
            Vector3f toDoor = onlyDoor().getWorldTranslation().subtract(playerNode.getLocalTranslation());
            toDoor.y = 0f;
            assertTrue(toDoor.length() < 3f, "too far from the door: " + toDoor);
            assertTrue(camera.getDirection().dot(toDoor) < 0f, "looking at the door");
            assertEquals(0f, playerNode.getLocalTranslation().y, 0.1f);
        }
    }

    @Test
    @DisplayName("TC09 - after the change the player stands on the floor and walks")
    void tc09_changeArea_playerCanWalk() {
        // arrange
        addArrival(Map.of());
        areas.enterArea(session, player);
        areas.changeArea(Area.LABORATORY, "test-arrival");
        run(30);
        assertNear(ARRIVAL_POSITION, playerNode.getLocalTranslation());

        // act
        player.onAction(GameAction.MOVE_FORWARD.name(), true, STEP);
        run(30);

        // assert
        Vector3f position = playerNode.getLocalTranslation();
        assertTrue(position.z < ARRIVAL_POSITION.z - 0.5f, "the player did not walk: " + position);
        assertEquals(0f, position.y, 0.1f);
    }

    @Test
    @DisplayName("TC10 - a yaw of 90 degrees in the marker makes the player look left")
    void tc10_changeArea_convertsDegrees() {
        // arrange
        addArrival(Map.of("yaw", "90"));
        areas.enterArea(session, player);

        // act
        areas.changeArea(Area.LABORATORY, "test-arrival");
        run(1);

        // assert
        assertNear(new Vector3f(-1f, 0f, 0f), camera.getDirection());
    }

    // ---------- Collected objects ----------

    @Test
    @DisplayName("TC11 - a collected object does not come back")
    void tc11_collectedObject_doesNotComeBack() {
        // arrange
        worldView.extraMarker = new MarkerInfo(MarkerType.CLUE, "test-clue", Map.of("item", "recording"));
        areas.enterArea(session, player);
        areas.changeArea(Area.LABORATORY, "entrance");
        assertNotNull(rootNode.getChild("extra"), "not collected yet");
        session.collect(worldView.extraMarker);

        // act + assert: leaving and coming back
        areas.changeArea(Area.OPEN_WORLD, "laboratory-exit");
        areas.changeArea(Area.LABORATORY, "entrance");
        areaNode("Laboratory");
        assertNull(rootNode.getChild("extra"));
        onlyDoor();

        // act + assert: starting from this area
        areas.leaveArea();
        areas.enterArea(session, player);
        areaNode("Laboratory");
        assertNull(rootNode.getChild("extra"));
    }

    private static Geometry box() {
        return new Geometry("extra", new Box(0.5f, 0.5f, 0.5f));
    }

    private static Node boxInsideNode() {
        Node object = new Node("extra");
        object.attachChild(new Geometry("mesh", new Box(0.5f, 0.5f, 0.5f)));
        return object;
    }

    /** Walks for a second towards -Z, starting two metres before the object. */
    private float walkThroughObject() {
        player.moveTo(ARRIVAL_POSITION.add(0f, 0f, 2f));
        player.turnTo(0f);
        run(1);
        player.onAction(GameAction.MOVE_FORWARD.name(), true, STEP);
        run(60);
        player.stop();
        return playerNode.getLocalTranslation().z;
    }

    @Test
    @DisplayName("TC12 - an object to collect never blocks the player")
    void tc12_collectible_doesNotBlockThePlayer() {
        for (Supplier<Spatial> object : List.<Supplier<Spatial>>of(
                AreaControllerTest::box, AreaControllerTest::boxInsideNode)) {
            // arrange
            setUp();
            worldView.extraObject = object;
            worldView.extraMarker = new MarkerInfo(MarkerType.CLUE, "test-clue", Map.of("item", "recording"));
            areas.enterArea(session, player);
            areas.changeArea(Area.LABORATORY, "entrance");

            // act + assert: before and after it is removed from the scene
            float before = walkThroughObject();
            assertTrue(before < ARRIVAL_POSITION.z - 1f, "blocked before collecting, z = " + before);

            rootNode.getChild("extra").removeFromParent();
            float after = walkThroughObject();
            assertTrue(after < ARRIVAL_POSITION.z - 1f, "blocked after collecting, z = " + after);
        }
    }
}
