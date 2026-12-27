package com.redechoes.ui.menu.controller;

public class OptionCommand implements Command {

    private final MenuActionTarget target;

    public OptionCommand(MenuActionTarget target) {
        this.target = target;
    }

    @Override
    public void execute() {
        if (target != null) {
            target.onOption();
        }
    }
}