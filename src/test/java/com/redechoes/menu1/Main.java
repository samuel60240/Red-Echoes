package menu1;

import javax.swing.SwingUtilities;
import menu1.view.Menu;
import menu1.controller.MenuFacade;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuFacade facade = new MenuFacade();
            Menu menu = new Menu(facade);
            menu.showMenu();
        });
    }
}