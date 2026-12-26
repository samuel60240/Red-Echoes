package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.jme3.app.Application;
import com.jme3.app.state.AppStateManager;
import com.jme3.asset.AssetManager;
import com.jme3.asset.DesktopAssetManager;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameSession;
import com.redechoes.game.model.GameState;
import com.redechoes.game.view.WorldView;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class InGameStateTest {

    /** WorldView that also remembers the last area shown. */
    static class RecordingWorldView extends WorldView {
        Area shown;

        RecordingWorldView(Node rootNode, AssetManager assetManager) {
            super(rootNode, assetManager);
        }

        @Override
        public Node showArea(Area area) {
            shown = area;
            return super.showArea(area);
        }
    }

    private Node rootNode;
    private Camera camera;
    private RecordingWorldView worldView;
    private InGameState inGameState;

    @BeforeEach
    void setUp() {
        rootNode = new Node("root");
        camera = new Camera(640, 480);
        worldView = new RecordingWorldView(rootNode, new DesktopAssetManager(true));
        inGameState = new InGameState(worldView);

        Application app = mock(Application.class);
        when(app.getCamera()).thenReturn(camera);
        AppStateManager stateManager = new AppStateManager(app);
        stateManager.attach(inGameState);
        stateManager.update(0f);
    }

    private GameSession sessionAt(Area area, Vector3f position) {
        return new GameSession(new GameState.Builder().area(area).posizione(position).build());
    }

    @Test
    @DisplayName("TC01 - the state starts disabled and shows no area")
    void tc01_start_isDisabled() {
        // assert
        assertFalse(inGameState.isEnabled());
        assertNull(worldView.shown);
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
        assertEquals(Area.LABORATORY, worldView.shown);
        assertEquals(1, rootNode.getQuantity());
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

        // assert
        Vector3f location = camera.getLocation();
        assertEquals(3f, location.x);
        assertEquals(-2f, location.z);
        assertTrue(location.y > 1f);
    }
}
