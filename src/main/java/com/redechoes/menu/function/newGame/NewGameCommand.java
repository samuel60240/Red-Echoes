package com.redechoes.menu.function.newGame;

import com.redechoes.menu.controller.Command;
import com.redechoes.menu.view.Menu;

/**
 * Comando del bottone "Nuova partita" (docs/uml/menu/architetture.puml).
 * Per ora la funzione non è implementata: apre il popup di lavori in corso.
 */
public class NewGameCommand implements Command {

    private final Menu menu;

    public NewGameCommand(Menu menu) {
        this.menu = menu;
    }

    @Override
    public void execute() {
        // TODO: collegare al sottosistema che gestisce "Nuova partita"
        menu.showWorkInProgress("Nuova partita");
    }
}
