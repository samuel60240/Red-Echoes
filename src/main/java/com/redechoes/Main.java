package com.redechoes;

import com.redechoes.controller.MenuController;
import com.redechoes.model.GameModel;
import com.redechoes.view.MainMenuView;

/**
 * Entry point of Red Echoes.
 */
public class Main {

    public static void main(String[] args) {
        GameModel model = new GameModel();
        MainMenuView menuView = new MainMenuView();
        MenuController menuController = new MenuController(model, menuView);
        menuController.start();
    }
}
