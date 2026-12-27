package com.redechoes.ui.menu.controller;

import com.redechoes.ui.menu.controller.commands.Command;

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