package com.redechoes.ui.menu.controller.commands;

import com.redechoes.ui.menu.controller.MenuActionTarget;

public class LoadGameCommand implements Command {

    private final MenuActionTarget target;

    public LoadGameCommand(MenuActionTarget target) {
        this.target = target;
    }

    @Override
    public void execute() {
        if (target != null) {
            target.onLoadGame();
        }
    }
}