package com.redechoes.menu1.function.option;

import com.redechoes.menu1.controller.Command;
import com.redechoes.menu1.view.Menu;

/**
 * Comando del bottone "Opzioni" (docs/uml/menu/architetture.puml).
 * Per ora la funzione non è implementata: apre il popup di lavori in corso.
 */
public class OptionCommand implements Command {

    private final Menu menu;

    public OptionCommand(Menu menu) {
        this.menu = menu;
    }

    @Override
    public void execute() {
        // TODO: collegare al sottosistema che gestisce "Opzioni"
        menu.showWorkInProgress("Opzioni");
    }
}
