package com.redechoes.ui.menu.controller.commands;

import com.redechoes.ui.menu.controller.MenuActionTarget;

public class NewGameCommand implements Command {

    private final MenuActionTarget target;

    public NewGameCommand(MenuActionTarget target) {
        this.target = target;
    }

    @Override
    public void execute() {
        if (target != null) {
            target.onNewGame();
        }
    }
}