package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.jme3.app.Application;
import com.jme3.app.state.AppStateManager;
import com.jme3.asset.DesktopAssetManager;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;
import com.redechoes.game.model.MarkerInfo;
import com.redechoes.game.model.MarkerType;
import com.redechoes.game.view.HudState;
import com.redechoes.game.view.PlayerCamera;
import com.redechoes.game.view.WorldView;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class InteractionStateTest {

    private static final float TPF = 1f / 60f;
    private static final float EYE_HEIGHT = 1.7f;
    private static final float HALF_SIZE = 0.25f;
    private static final List<String> PROMPT = List.of("Premi E - " + FakeInteractable.PROMPT);

    private Node area;
    private Node guiNode;
    private WorldView worldView;
    private PlayerCamera camera;
    private HudState hud;
    private AppStateManager stateManager;
    private InteractionState interaction;
    private GameSession session;

    @BeforeEach
    void setUp() {
        area = new Node("area");
        worldView = AreaFixture.newWorldView(new Node("root"));
        worldView.showArea(area);

        Camera view = new Camera(640, 480);
        camera = new PlayerCamera(view);
        look(0f);
        guiNode = new Node("gui");
        hud = new HudState(guiNode);
        interaction = new InteractionState(worldView, camera, hud, new KeyBindings());

        Application app = mock(Application.class);
        when(app.getAssetManager()).thenReturn(new DesktopAssetManager(true));
        when(app.getCamera()).thenReturn(view);
        stateManager = new AppStateManager(app);
        stateManager.attachAll(hud, interaction);
        stateManager.update(0f);
        session = new GameSession(new GameState.Builder().build());
    }

    /** Looks horizontally from the origin: 0 is -Z, where the objects are. */
    private void look(float yaw) {
        camera.place(new Vector3f(), yaw, 0f);
    }

    /** Box at eye height, whose near side is at the given distance. */
    private Geometry addBox(float distance) {
        Geometry box = new Geometry("box", new Box(HALF_SIZE, HALF_SIZE, HALF_SIZE));
        box.setLocalTranslation(0f, EYE_HEIGHT, -distance - HALF_SIZE);
        area.attachChild(box);
        return box;
    }

    private FakeInteractable addObject(float distance) {
        FakeInteractable object = new FakeInteractable();
        addBox(distance).addControl(object);
        return object;
    }

    private List<String> textsAfterUpdate() {
        stateManager.update(TPF);
        return AreaFixture.shownTexts(guiNode);
    }

    // ---------- Prompt ----------

    @Test
    @DisplayName("TC01 - looking at an object shows the key and its prompt")
    void tc01_update_showsPrompt() {
        // arrange
        addObject(2f);

        // act
        interaction.start(session);

        // assert
        assertEquals(PROMPT, textsAfterUpdate());
    }

    @Test
    @DisplayName("TC02 - an object is reachable up to 2.5 metres")
    void tc02_update_respectsMaxDistance() {
        // arrange
        interaction.start(session);

        // act + assert
        FakeInteractable tooFar = addObject(2.55f);
        assertEquals(List.of(), textsAfterUpdate());
        interaction.interact();
        assertTrue(tooFar.uses.isEmpty());

        addObject(2.45f);
        assertEquals(PROMPT, textsAfterUpdate());
    }

    @Test
    @DisplayName("TC03 - a wall in front of an object hides it")
    void tc03_update_wallHidesObject() {
        // arrange
        interaction.start(session);
        FakeInteractable object = addObject(2f);
        Geometry wall = addBox(1f);

        // act + assert
        assertEquals(List.of(), textsAfterUpdate());
        interaction.interact();
        assertTrue(object.uses.isEmpty());

        wall.removeFromParent();
        assertEquals(PROMPT, textsAfterUpdate());
    }

    @Test
    @DisplayName("TC04 - the behaviour can be on a parent of the object that is hit")
    void tc04_behaviour_onParentNode() {
        // arrange: model > part > box
        interaction.start(session);
        Node model = new Node("model");
        Node part = new Node("part");
        model.attachChild(part);
        part.attachChild(addBox(2f));
        area.attachChild(model);
        FakeInteractable object = new FakeInteractable();
        model.addControl(object);

        // act + assert
        assertEquals(PROMPT, textsAfterUpdate());
        interaction.interact();
        assertEquals(1, object.uses.size());
    }

    // ---------- Use ----------

    @Test
    @DisplayName("TC05 - interact uses the closest object with the current session")
    void tc05_interact_usesTarget() {
        // arrange
        interaction.start(session);
        FakeInteractable near = addObject(1f);
        FakeInteractable far = addObject(2f);

        // act
        interaction.interact();

        // assert
        assertEquals(1, near.uses.size());
        assertSame(session, near.uses.get(0));
        assertTrue(far.uses.isEmpty());
    }

    @Test
    @DisplayName("TC06 - without an object in front nothing is used")
    void tc06_interact_withoutTarget() {
        // arrange
        interaction.start(session);
        FakeInteractable object = addObject(2f);
        look(FastMath.PI);

        // act + assert
        assertDoesNotThrow(() -> interaction.interact());
        assertTrue(object.uses.isEmpty());

        look(0f);
        interaction.interact();
        assertEquals(1, object.uses.size());
    }

    @Test
    @DisplayName("TC07 - while disabled the HUD is hidden and nothing is used")
    void tc07_disabled_hidesHud() {
        // arrange
        FakeInteractable object = addObject(2f);

        // assert: disabled at startup, when the main menu is open
        assertFalse(interaction.isEnabled());
        assertEquals(0, guiNode.getQuantity());

        // act + assert
        interaction.start(session);
        assertEquals(PROMPT, textsAfterUpdate());

        interaction.setEnabled(false);
        stateManager.update(TPF);
        assertEquals(0, guiNode.getQuantity());
        interaction.interact();
        assertTrue(object.uses.isEmpty());

        interaction.setEnabled(true);
        assertEquals(PROMPT, textsAfterUpdate());
    }

    @Test
    @DisplayName("TC08 - after collecting, the prompt disappears and the object is not collected again")
    void tc08_collect_onlyOnce() {
        // arrange
        interaction.start(session);
        addBox(2f).addControl(new CollectibleControl(
                new MarkerInfo(MarkerType.CLUE, "clue_1", Map.of("item", "recording")), worldView, hud));
        assertEquals(List.of("Premi E - Raccogli l'indizio"), textsAfterUpdate());

        // act
        interaction.interact();
        interaction.interact();

        // assert
        assertEquals(List.of("Indizio raccolto"), textsAfterUpdate());
        assertEquals(List.of("recording"), session.toGameState().getIndizi());
        assertEquals(0, area.getQuantity());
    }

    @Test
    @DisplayName("TC09 - looking away hides the prompt")
    void tc09_lookAway_hidesPrompt() {
        // arrange
        interaction.start(session);
        addObject(2f);
        assertEquals(PROMPT, textsAfterUpdate());

        // act + assert
        look(FastMath.HALF_PI);
        assertEquals(List.of(), textsAfterUpdate());

        look(0f);
        assertEquals(PROMPT, textsAfterUpdate());
    }
}
