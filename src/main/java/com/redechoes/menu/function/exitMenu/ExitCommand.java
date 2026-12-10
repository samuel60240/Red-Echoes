package com.redechoes.menu.function.exitMenu;

import com.redechoes.menu.controller.Command;
import com.redechoes.menu.view.Menu;

/**
 * Comando del bottone "Esci": chiede conferma al giocatore e passa la risposta
 * a {@link ExitManager#requestExit(boolean)}.
 */
public class ExitCommand implements Command {

    private final Menu menu;
    private final ExitManager exitManager;

    public ExitCommand(Menu menu, ExitManager exitManager) {
        this.menu = menu;
        this.exitManager = exitManager;
    }

    @Override
    public void execute() {
        menu.askConfirmation("Vuoi uscire dal gioco?", exitManager::requestExit);
    }
}
