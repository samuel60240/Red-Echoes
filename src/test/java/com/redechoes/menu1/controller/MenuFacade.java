package com.redechoes.menu1.controller;

import com.redechoes.menu1.function.continueGame.ContinueGameCommand;
import com.redechoes.menu1.function.exitMenu.ExitCommand;
import com.redechoes.menu1.function.exitMenu.ExitManager;
import com.redechoes.menu1.function.loadGame.LoadGameCommand;
import com.redechoes.menu1.function.newGame.NewGameCommand;
import com.redechoes.menu1.function.option.OptionCommand;
import com.redechoes.menu1.view.Menu;

/**
 * Facade del menu principale (docs/uml/menu/architetture.puml).
 *
 * Tiene i cinque {@link Command} del menu e ogni metodo invoca quello del
 * bottone corrispondente.
 */
public class MenuFacade {

    private final Command newGameCommand;
    private final Command loadGameCommand;
    private final Command continueGameCommand;
    private final Command optionCommand;
    private final Command exitCommand;

    public MenuFacade(Menu menu) {
        this.newGameCommand = new NewGameCommand(menu);
        this.loadGameCommand = new LoadGameCommand(menu);
        this.continueGameCommand = new ContinueGameCommand(menu);
        this.optionCommand = new OptionCommand(menu);
        this.exitCommand = new ExitCommand(menu, new ExitManager(menu));
    }

    public void NewGameButton() {
        newGameCommand.execute();
    }

    public void LoadGameButton() {
        loadGameCommand.execute();
    }

    public void ContinueGameButton() {
        continueGameCommand.execute();
    }

    public void OptionButton() {
        optionCommand.execute();
    }

    public void ExitButton() {
        exitCommand.execute();
    }
}
