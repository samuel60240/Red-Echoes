package com.redechoes.game.controller;

import com.jme3.app.Application;
import com.jme3.app.state.AppState;
import com.jme3.app.state.BaseAppState;
import com.redechoes.game.view.PauseMenu;

/** Enabled while the game is paused. It starts disabled. */
public class PauseState extends BaseAppState {

    private final InGameState inGameState;
    private final PauseMenu pauseMenu;
    private final AppState menuState;

    /** The main menu is a generic AppState, so that the game does not depend on the menu classes. */
    public PauseState(InGameState inGameState, PauseMenu pauseMenu, AppState menuState) {
        this.inGameState = inGameState;
        this.pauseMenu = pauseMenu;
        this.menuState = menuState;
        setEnabled(false);
    }

    /** Pauses the game, or resumes it if it is already paused. */
    public void toggle() {
        if (isEnabled()) {
            resume();
        } else {
            setEnabled(true);
        }
    }

    public void resume() {
        setEnabled(false);
        inGameState.setPaused(false);
    }

    /** Ends the game without saving it. */
    public void returnToMenu() {
        setEnabled(false);
        inGameState.setEnabled(false);
        menuState.setEnabled(true);
    }

    @Override
    protected void initialize(Application app) {
        inGameState.setPauseAction(this::toggle);
        pauseMenu.setActions(this::resume, this::returnToMenu);
    }

    @Override
    protected void cleanup(Application app) {
        // Nothing to release: onDisable() already hides the pause menu
    }

    @Override
    protected void onEnable() {
        inGameState.setPaused(true);
        pauseMenu.show();
    }

    @Override
    protected void onDisable() {
        pauseMenu.hide();
    }
}
