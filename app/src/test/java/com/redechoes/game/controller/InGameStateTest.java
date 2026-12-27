package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.jme3.app.Application;
import com.jme3.app.state.AppStateManager;
import com.jme3.asset.DesktopAssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;
import com.redechoes.game.view.HudState;
import com.redechoes.game.view.PlayerCamera;
import com.redechoes.game.view.WorldView;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class InGameStateTest {

    private static final float TPF = 1f / 60f;
    private static final float TOLERANCE = 0.05f;

    private Node rootNode;
    private Node guiNode;
    private Camera camera;
    private BulletAppState physics;
    private FakeMouseCursor cursor;
    private FakeKeyInput keyboard;
    private InputManager input;
    private AppStateManager stateManager;
    private InGameState inGameState;

    @BeforeEach
    void setUp() {
        rootNode = new Node("root");
        camera = new Camera(640, 480);
        WorldView worldView = AreaFixture.newWorldView(rootNode);
        physics = new BulletAppState();
        physics.setEnabled(false);
        cursor = new FakeMouseCursor();
        keyboard = new FakeKeyInput();
        input = keyboard.newInputManager();
        guiNode = new Node("gui");
        HudState hud = new HudState(guiNode);
        PlayerCamera playerCamera = new PlayerCamera(camera);
        KeyBindings keys = new KeyBindings();
        InteractionState interaction = new InteractionState(worldView, playerCamera, hud, keys);
        inGameState = new InGameState(AreaFixture.newAreaController(worldView, physics, hud), interaction,
                worldView, physics, playerCamera, cursor, keys);

        Application app = mock(Application.class);
        when(app.getInputManager()).thenReturn(input);
        when(app.getAssetManager()).thenReturn(new DesktopAssetManager(true));
        when(app.getCamera()).thenReturn(camera);
        stateManager = new AppStateManager(app);
        when(app.getStateManager()).thenReturn(stateManager);
        stateManager.attachAll(physics, hud, interaction, inGameState);
        stateManager.update(0f);
    }

    /** Runs the frames by hand, in the same order as SimpleApplication: no window and no real time. */
    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            input.update(TPF);
            stateManager.update(TPF);
            rootNode.updateLogicalState(TPF);
            stateManager.render(null);
            stateManager.postRender();
        }
    }

    private List<Node> players() {
        return rootNode.descendantMatches(Node.class).stream()
                .filter(node -> node.getControl(PlayerControl.class) != null)
                .toList();
    }

    private Vector3f playerPosition() {
        List<Node> players = players();
        assertEquals(1, players.size(), "players in the scene");
        return players.get(0).getLocalTranslation().clone();
    }

    private int bodies() {
        return physics.getPhysicsSpace().getRigidBodyList().size();
    }

    private void assertNear(Vector3f expected, Vector3f actual) {
        assertTrue(expected.distance(actual) < TOLERANCE, "expected " + expected + " but was " + actual);
    }

    private GameSession sessionAt(Area area, Vector3f position) {
        return new GameSession(new GameState.Builder().area(area).posizione(position).build());
    }

    @Test
    @DisplayName("TC01 - the state starts disabled and shows no area")
    void tc01_start_isDisabled() {
        // assert
        assertFalse(inGameState.isEnabled());
        assertEquals(0, rootNode.getQuantity());
    }

    @Test
    @DisplayName("TC02 - startGame enables the state and shows the area of the session")
    void tc02_startGame_showsSessionArea() {
        // arrange
        GameSession session = sessionAt(Area.LABORATORY, new Vector3f());

        // act
        inGameState.startGame(session);

        // assert
        assertTrue(inGameState.isEnabled());
        assertSame(session, inGameState.getSession());
        assertNotNull(rootNode.getChild("Laboratory"));
    }

    @Test
    @DisplayName("TC03 - disabling the state removes the area")
    void tc03_disable_removesArea() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));

        // act
        inGameState.setEnabled(false);

        // assert
        assertEquals(0, rootNode.getQuantity());
    }

    @Test
    @DisplayName("TC04 - the camera starts above the saved position")
    void tc04_startGame_placesCamera() {
        // act
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f(3f, 1f, -2f)));
        run(1);

        // assert
        Vector3f location = camera.getLocation();
        assertEquals(3f, location.x, TOLERANCE);
        assertEquals(-2f, location.z, TOLERANCE);
        assertTrue(location.y > 1f);
    }

    // ---------- Player and physics ----------

    @Test
    @DisplayName("TC05 - the player starts from the position of the session")
    void tc05_startGame_placesPlayer() {
        // act
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f(3f, 0f, -2f)));
        run(1);

        // assert
        assertNear(new Vector3f(3f, 0f, -2f), playerPosition());
        assertNear(new Vector3f(3f, 0f, -2f), inGameState.getSession().getPosition());
    }

    @Test
    @DisplayName("TC06 - the physics runs only during the game")
    void tc06_physics_runsOnlyDuringGame() {
        // act + assert
        assertFalse(physics.isEnabled());

        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        assertTrue(physics.isEnabled());

        inGameState.setEnabled(false);
        assertFalse(physics.isEnabled());
    }

    @Test
    @DisplayName("TC07 - no body is left in the physics space after the game")
    void tc07_disable_removesBodies() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        run(1);
        assertEquals(2, bodies(), "area and player");

        // act
        inGameState.setEnabled(false);

        // assert
        assertEquals(0, bodies());
    }

    @Test
    @DisplayName("TC08 - the cursor is visible again after the game")
    void tc08_disable_showsCursor() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        assertFalse(cursor.visible);

        // act
        inGameState.setEnabled(false);

        // assert
        assertTrue(cursor.visible);
    }

    // ---------- Pause ----------

    @Test
    @DisplayName("TC09 - pausing stops a walking player and keeps the area")
    void tc09_pause_stopsPlayer() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        keyboard.press(KeyInput.KEY_W);
        run(30);
        assertTrue(playerPosition().z < -0.5f, "the player did not walk");

        // act
        inGameState.setPaused(true);
        run(1); // the physics step already started may still end
        Vector3f paused = playerPosition();
        run(30);

        // assert
        assertEquals(paused, playerPosition());
        assertTrue(inGameState.isEnabled());
        assertNotNull(rootNode.getChild("OpenWorld"));
    }

    @Test
    @DisplayName("TC10 - resuming continues from the same place")
    void tc10_resume_continuesFromSamePlace() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        keyboard.press(KeyInput.KEY_W);
        run(30);
        keyboard.release(KeyInput.KEY_W);
        inGameState.setPaused(true);
        run(30);
        Vector3f paused = playerPosition();

        // act + assert
        inGameState.setPaused(false);
        run(1);
        assertNear(paused, playerPosition());

        keyboard.press(KeyInput.KEY_W);
        run(30);
        assertTrue(playerPosition().z < paused.z - 0.5f, "the player did not walk again");
    }

    @Test
    @DisplayName("TC11 - Esc runs the pause action, also while paused")
    void tc11_escape_runsPauseAction() {
        // arrange
        AtomicInteger calls = new AtomicInteger();
        inGameState.setPauseAction(calls::incrementAndGet);
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));

        // act + assert
        keyboard.press(KeyInput.KEY_ESCAPE);
        keyboard.release(KeyInput.KEY_ESCAPE);
        run(1);
        assertEquals(1, calls.get());

        inGameState.setPaused(true);
        keyboard.press(KeyInput.KEY_ESCAPE);
        keyboard.release(KeyInput.KEY_ESCAPE);
        run(1);
        assertEquals(2, calls.get());
    }

    @Test
    @DisplayName("TC12 - a new game after leaving from the pause starts clean")
    void tc12_secondGame_startsClean() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        run(1);
        inGameState.setPaused(true);
        inGameState.setEnabled(false);

        // act
        inGameState.startGame(sessionAt(Area.LABORATORY, new Vector3f(1f, 0f, 2f)));
        run(1);

        // assert
        assertNear(new Vector3f(1f, 0f, 2f), playerPosition());
        assertEquals(2, bodies(), "area and player");
        assertFalse(cursor.visible);

        keyboard.press(KeyInput.KEY_W);
        run(30);
        assertTrue(playerPosition().z < 1.5f, "the player did not walk");
    }

    @Test
    @DisplayName("TC13 - pressing W while paused does not move the player")
    void tc13_pause_ignoresMovementKeys() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        run(30);
        inGameState.setPaused(true);
        run(1);
        Vector3f paused = playerPosition();

        // act
        keyboard.press(KeyInput.KEY_W);
        run(30);

        // assert
        assertEquals(paused, playerPosition());
    }

    @Test
    @DisplayName("TC14 - the cursor is hidden during the game and visible while paused")
    void tc14_cursor_isVisibleOnlyWhilePaused() {
        // act + assert
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        assertFalse(cursor.visible);

        inGameState.setPaused(true);
        assertTrue(cursor.visible);

        inGameState.setPaused(false);
        assertFalse(cursor.visible);
    }

    // ---------- Area change ----------

    @Test
    @DisplayName("TC15 - ending the game after an area change leaves nothing behind")
    void tc15_disable_afterAreaChange_removesEverything() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        run(1);
        List<Spatial> doors = rootNode.descendantMatches(Spatial.class).stream()
                .filter(object -> object.getControl(DoorControl.class) != null)
                .toList();
        assertEquals(1, doors.size(), "doors in the area");
        doors.get(0).getControl(DoorControl.class).interact(inGameState.getSession());
        run(1);
        assertEquals(Area.LABORATORY, inGameState.getSession().getArea());
        assertEquals(2, bodies(), "area and player");

        // act
        inGameState.setEnabled(false);

        // assert
        assertEquals(0, bodies());
        assertEquals(0, rootNode.getQuantity());
    }

    // ---------- Interaction ----------

    /** Puts an object in front of a player that starts at the origin. */
    private FakeInteractable addObjectInFront() {
        Geometry box = new Geometry("box", new Box(0.25f, 0.25f, 0.25f));
        box.setLocalTranslation(0f, 1.7f, -2f);
        FakeInteractable object = new FakeInteractable();
        box.addControl(object);
        ((Node) rootNode.getChild("OpenWorld")).attachChild(box);
        return object;
    }

    private List<String> shownTexts() {
        return AreaFixture.shownTexts(guiNode);
    }

    private void pressAndReleaseE() {
        keyboard.press(KeyInput.KEY_E);
        keyboard.release(KeyInput.KEY_E);
        run(1);
    }

    /** Puts the player at the given position, looks at the target, checks the prompt and presses E. */
    private void use(Vector3f position, Vector3f target, String prompt) {
        PlayerControl player = players().get(0).getControl(PlayerControl.class);
        Vector3f toTarget = target.subtract(position.add(0f, 1.7f, 0f));
        float horizontal = FastMath.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);
        player.moveTo(position);
        player.turnTo(FastMath.atan2(-toTarget.x, -toTarget.z));
        player.onAnalog(GameAction.LOOK_DOWN.name(), FastMath.atan2(-toTarget.y, horizontal), TPF);
        run(5);
        assertTrue(shownTexts().contains("Premi E - " + prompt), prompt + " not in " + shownTexts());
        pressAndReleaseE();
    }

    private void collectEquipment() {
        use(new Vector3f(1.5f, 0f, -1.5f), new Vector3f(1.5f, 0.25f, -3f), "Raccogli l'equipaggiamento");
    }

    @Test
    @DisplayName("TC16 - E uses the object in front once for each press")
    void tc16_interactKey_usesObjectOnce() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        FakeInteractable object = addObjectInFront();
        run(5);

        // act + assert
        keyboard.press(KeyInput.KEY_E);
        run(30);
        assertEquals(1, object.uses.size(), "key held down");

        keyboard.release(KeyInput.KEY_E);
        run(1);
        assertEquals(1, object.uses.size(), "key released");

        pressAndReleaseE();
        assertEquals(2, object.uses.size(), "key pressed again");
        assertSame(inGameState.getSession(), object.uses.get(0));
    }

    @Test
    @DisplayName("TC17 - while paused the HUD is hidden and E does nothing")
    void tc17_pause_hidesHudAndIgnoresInteraction() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        FakeInteractable object = addObjectInFront();
        run(5);
        List<String> prompt = List.of("Premi E - " + FakeInteractable.PROMPT);
        assertEquals(prompt, shownTexts());

        // act + assert
        inGameState.setPaused(true);
        pressAndReleaseE();
        assertEquals(0, guiNode.getQuantity());
        assertTrue(object.uses.isEmpty());

        inGameState.setPaused(false);
        run(1);
        assertEquals(prompt, shownTexts());
        assertTrue(object.uses.isEmpty());
        pressAndReleaseE();
        assertEquals(1, object.uses.size());
    }

    @Test
    @DisplayName("TC18 - after the game the HUD is hidden, and a new game starts without collected objects")
    void tc18_newGame_startsWithoutCollectedObjects() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        collectEquipment();
        assertTrue(shownTexts().contains("Equipaggiamento raccolto"));
        assertNull(rootNode.getChild("Collectible"));

        // act + assert
        inGameState.setEnabled(false);
        assertEquals(0, guiNode.getQuantity());

        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        run(1);
        assertNotNull(guiNode.getChild("Crosshair"));
        assertEquals(List.of(), shownTexts());
        assertNotNull(rootNode.getChild("Collectible"));
        assertEquals(List.of(), inGameState.getSession().toGameState().getInventario());
    }

    @Test
    @DisplayName("TC19 - equipment, door, clue and way back, using only E")
    void tc19_fullRoute_withInteractionKey() {
        // arrange
        inGameState.startGame(sessionAt(Area.OPEN_WORLD, new Vector3f()));
        GameSession session = inGameState.getSession();

        // act + assert
        collectEquipment();
        assertEquals(List.of("placeholder-equipment"), session.toGameState().getInventario());

        use(new Vector3f(8f, 0f, -4f), new Vector3f(8f, 1.25f, -6f), "Entra nel laboratorio");
        assertEquals(Area.LABORATORY, session.getArea());

        use(new Vector3f(-2f, 0f, -3.5f), new Vector3f(-2f, 1.1f, -5f), "Raccogli l'indizio");
        assertEquals(List.of("placeholder-clue"), session.toGameState().getIndizi());

        use(new Vector3f(6f, 0f, -7.5f), new Vector3f(6f, 1.25f, -9.5f), "Esci dal laboratorio");
        assertEquals(Area.OPEN_WORLD, session.getArea());
        assertNull(rootNode.getChild("Collectible"), "the equipment came back");
        assertEquals(2, bodies(), "area and player");
    }

    // ---------- Loading a save ----------

    @Test
    @DisplayName("TC20 - the objects collected in the loaded save do not appear")
    void tc20_loadedGame_hidesCollectedObjects() {
        // arrange
        GameState.Builder saved = new GameState.Builder().raccolti(List.of("OPEN_WORLD/equipment-case"));

        // act + assert
        inGameState.startGame(new GameSession(saved.area(Area.OPEN_WORLD).build()));
        run(1);
        assertNull(rootNode.getChild("Collectible"), "collected object");
        inGameState.setEnabled(false);

        // the clue of the laboratory was not collected
        inGameState.startGame(new GameSession(saved.area(Area.LABORATORY).build()));
        run(1);
        assertNotNull(rootNode.getChild("Collectible"), "object not collected");
    }
}
