package com.redechoes;

import com.redechoes.menu.view.Menu;

/**
 * Punto di avvio del menu principale.
 * Crea il {@link Menu} e lo mostra (vedi docs/uml/menu/sequence.puml).
 */
public class Main {

    public static void main(String[] args) {
        Menu menu = new Menu();
        menu.showMenu();
    }
}
