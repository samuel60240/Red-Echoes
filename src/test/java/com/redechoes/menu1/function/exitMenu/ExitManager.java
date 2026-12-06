package com.redechoes.menu1.function.exitMenu;

import com.redechoes.menu1.view.Menu;

/**
 * Gestisce l'uscita dal gioco (docs/uml/menu/function/ExitMenu).
 * Se l'uscita è confermata chiude il gioco, altrimenti la annulla.
 */
public class ExitManager {

    private final Menu menu;

    public ExitManager(Menu menu) {
        this.menu = menu;
    }

    public void requestExit(boolean confirm) {
        if (confirm) {
            closeGame();
        } else {
            cancelExit();
        }
    }

    private void closeGame() {
        System.out.println("[ExitManager] Chiusura del gioco");
        menu.close();
    }

    private void cancelExit() {
        System.out.println("[ExitManager] Uscita annullata");
    }
}
