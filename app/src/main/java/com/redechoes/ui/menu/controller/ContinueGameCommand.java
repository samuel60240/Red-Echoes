package com.redechoes.ui.menu.controller;

public class ContinueGameCommand implements Command {

    private final MenuActionTarget target;

    public ContinueGameCommand(MenuActionTarget target) {
        this.target = target;
    }

    @Override
    public void execute() {
        if (target != null) {
            target.onContinueGame();
        }
    }
}
