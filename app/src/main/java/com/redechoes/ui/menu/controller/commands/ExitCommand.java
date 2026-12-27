package com.redechoes.ui.menu.controller.commands;

import com.redechoes.ui.menu.controller.MenuActionTarget;

public class ExitCommand implements Command {

    private final MenuActionTarget target;

    public ExitCommand(MenuActionTarget target) {
        this.target = target;
    }

    @Override
    public void execute() {
        if (target != null) {
            target.onExit();
        }
    }
}