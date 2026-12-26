package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jme3.app.Application;
import com.jme3.app.state.AppState;
import com.jme3.app.state.AppStateManager;
import com.jme3.asset.DesktopAssetManager;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameState;
import com.redechoes.game.view.WorldView;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class WorldInitializerTest {

    private AppState menuState;
    private InGameState inGameState;
    private WorldInitializer worldInitializer;

    @BeforeEach
    void setUp() {
        menuState = mock(AppState.class);
        inGameState = new InGameState(new WorldView(new Node("root"), new DesktopAssetManager(true)));
        worldInitializer = new WorldInitializer(menuState, inGameState);

        Application app = mock(Application.class);
        when(app.getCamera()).thenReturn(new Camera(640, 480));
        AppStateManager stateManager = new AppStateManager(app);
        stateManager.attach(inGameState);
        stateManager.update(0f);
    }

    @Test
    @DisplayName("TC01 - init starts the game with the given state")
    void tc01_init_startsGame() {
        // arrange
        GameState state = new GameState.Builder().capitolo(2).area(Area.LABORATORY).build();

        // act
        worldInitializer.init(state);

        // assert
        assertTrue(inGameState.isEnabled());
        GameState played = inGameState.getSession().toGameState();
        assertEquals(2, played.getCapitolo());
        assertEquals(Area.LABORATORY, played.getArea());
    }

    @Test
    @DisplayName("TC02 - init disables the menu")
    void tc02_init_disablesMenu() {
        // act
        worldInitializer.init(new GameState.Builder().build());

        // assert
        verify(menuState).setEnabled(false);
    }
}
