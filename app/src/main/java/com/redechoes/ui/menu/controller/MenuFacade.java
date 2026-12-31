package com.redechoes.ui.menu.controller;

import com.redechoes.ui.menu.controller.commands.Command;
import com.redechoes.ui.menu.controller.commands.ContinueGameCommand;
import com.redechoes.ui.menu.controller.commands.ExitCommand;
import com.redechoes.ui.menu.controller.commands.LoadGameCommand;
import com.redechoes.ui.menu.controller.commands.NewGameCommand;
import com.redechoes.ui.menu.controller.commands.OptionCommand;

public class MenuFacade {

    private final Command newGameCommand;
    private final Command loadGameCommand;
    private final Command continueGameCommand;
    private final Command optionCommand;
    private final Command exitCommand;

    public MenuFacade(
            Command newGameCommand,
            Command loadGameCommand,
            Command continueGameCommand,
            Command optionCommand,
            Command exitCommand
    ) {
        this.newGameCommand = newGameCommand;
        this.loadGameCommand = loadGameCommand;
        this.continueGameCommand = continueGameCommand;
        this.optionCommand = optionCommand;
        this.exitCommand = exitCommand;
    }

    public MenuFacade(MenuActionTarget target) {
        this(
                new NewGameCommand(target),
                new LoadGameCommand(target),
                new ContinueGameCommand(target),
                new OptionCommand(target),
                new ExitCommand(target)
        );
    }

    public void NewGameButton() {
        if (newGameCommand != null) {
            newGameCommand.execute();
        }
    }

    public void LoadGameButton() {
        if (loadGameCommand != null) {
            loadGameCommand.execute();
        }
    }

    public void ContinueGameButton() {
        if (continueGameCommand != null) {
            continueGameCommand.execute();
        }
    }

    public void OptionButton() {
        if (optionCommand != null) {
            optionCommand.execute();
        }
    }

    public void ExitButton() {
        if (exitCommand != null) {
            exitCommand.execute();
        }
    }
}