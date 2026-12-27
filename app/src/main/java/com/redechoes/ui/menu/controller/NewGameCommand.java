package com.redechoes.ui.menu.controller;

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