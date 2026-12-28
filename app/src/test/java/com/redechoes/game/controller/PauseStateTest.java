package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.jme3.app.Application;
import com.jme3.app.state.AppState;
import com.jme3.app.state.AppStateManager;
import com.redechoes.game.view.PauseMenu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class PauseStateTest {

    private InGameState inGameState;
    private PauseMenu pauseMenu;
    private AppState menuState;
    private PauseState pauseState;

    @BeforeEach
    void setUp() {
        inGameState = mock(InGameState.class);
        pauseMenu = mock(PauseMenu.class);
        menuState = mock(AppState.class);
        pauseState = new PauseState(inGameState, pauseMenu, menuState);

        AppStateManager stateManager = new AppStateManager(mock(Application.class));
        stateManager.attach(pauseState);
        stateManager.update(0f);
    }

    @Test
    @DisplayName("TC01 - the state starts disabled and shows no pause menu")
    void tc01_start_isDisabled() {
        // assert
        assertFalse(pauseState.isEnabled());
        verify(pauseMenu, never()).show();
        verify(inGameState, never()).setPaused(true);
    }

    @Test
    @DisplayName("TC02 - toggle pauses the game and shows the pause menu")
    void tc02_toggle_pausesGame() {
        // act
        pauseState.toggle();

        // assert
        assertTrue(pauseState.isEnabled());
        verify(inGameState).setPaused(true);
        verify(pauseMenu).show();
    }

    @Test
    @DisplayName("TC03 - resume or a second toggle continues the game and hides the pause menu")
    void tc03_resume_continuesGame() {
        // resume, then a second toggle
        assertResumes(pauseState::resume);
        setUp();
        assertResumes(pauseState::toggle);
    }

    private void assertResumes(Runnable resumeAction) {
        // arrange
        pauseState.toggle();
        verify(inGameState).setPaused(true);

        // act
        resumeAction.run();

        // assert
        assertFalse(pauseState.isEnabled());
        verify(inGameState).setPaused(false);
        verify(pauseMenu).hide();
        verify(menuState, never()).setEnabled(true);
    }

    @Test
    @DisplayName("TC04 - returnToMenu ends the game and shows the main menu")
    void tc04_returnToMenu_endsGame() {
        // arrange
        pauseState.toggle();

        // act
        pauseState.returnToMenu();

        // assert
        assertFalse(pauseState.isEnabled());
        verify(pauseMenu).hide();
        verify(inGameState).setEnabled(false);
        verify(menuState).setEnabled(true);
    }
}
