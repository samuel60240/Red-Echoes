package com.redechoes.controller;

import com.redechoes.model.GameModel;
import com.redechoes.model.MenuOption;
import com.redechoes.view.MainMenuView;

/**
 * Handles the player's input in the main menu and updates the model.
 */
public class MenuController {

    private final GameModel model;
    private final MainMenuView view;

    public MenuController(GameModel model, MainMenuView view) {
        this.model = model;
        this.view = view;
        this.view.setOnOptionSelected(this::handle);
    }

    public void start() {
        view.show();
    }

    void handle(MenuOption option) {
        switch (option) {
            case NEW_GAME -> {
                view.hide();
                model.startNewGame();
            }
            case LOAD_GAME -> {
                if (model.hasSavedGame()) {
                    view.hide();
                    model.loadGame();
                }
            }
            case SETTINGS -> {
                // TODO: open the settings menu
            }
            case EXIT -> System.exit(0);
        }
    }
}
