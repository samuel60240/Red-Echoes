package com.redechoes.menu.function.continueGame;

import com.redechoes.menu.controller.Command;
import com.redechoes.menu.view.Menu;

/**
 * Comando del bottone "Continua partita" (docs/uml/menu/architetture.puml).
 * Per ora la funzione non è implementata: apre il popup di lavori in corso.
 */
public class ContinueGameCommand implements Command {

    private final Menu menu;

    public ContinueGameCommand(Menu menu) {
        this.menu = menu;
    }

    @Override
    public void execute() {
        // TODO: collegare al sottosistema che gestisce "Continua partita"
        menu.showWorkInProgress("Continua partita");
    }
}
