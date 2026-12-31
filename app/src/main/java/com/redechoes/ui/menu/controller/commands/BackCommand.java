package com.redechoes.ui.menu.controller.commands;

import com.redechoes.ui.screen.ScreenStack;

public class BackCommand implements Command {

    private final ScreenStack screens;

    public BackCommand(ScreenStack screens) {
        this.screens = screens;
    }

    @Override
    public void execute() {
        screens.pop();
    }
}
