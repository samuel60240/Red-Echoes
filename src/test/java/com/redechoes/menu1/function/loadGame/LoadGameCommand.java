package com.redechoes.menu1.function.loadGame;

import com.redechoes.menu1.controller.Command;
import com.redechoes.menu1.view.Menu;

/**
 * Comando del bottone "Carica partita" (docs/uml/menu/architetture.puml).
 * Per ora la funzione non è implementata: apre il popup di lavori in corso.
 */
public class LoadGameCommand implements Command {

    private final Menu menu;

    public LoadGameCommand(Menu menu) {
        this.menu = menu;
    }

    @Override
    public void execute() {
        // TODO: collegare al sottosistema che gestisce "Carica partita"
        menu.showWorkInProgress("Carica partita");
    }
}
