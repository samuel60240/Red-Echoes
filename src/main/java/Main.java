
import com.jme3.app.SimpleApplication;
import com.redechoes.menu.controller.ContinueGameCommand;
import com.redechoes.menu.controller.ExitCommand;
import com.redechoes.menu.controller.LoadGameCommand;
import com.redechoes.menu.controller.MenuActionTarget;
import com.redechoes.menu.controller.MenuFacade;
import com.redechoes.menu.controller.NewGameCommand;
import com.redechoes.menu.controller.OptionCommand;
import com.redechoes.menu.view.Menu;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.style.BaseStyles;

public class Main extends SimpleApplication {

    private Menu menu;

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);
        BaseStyles.loadGlassStyle();
        GuiGlobals.getInstance().getStyles().setDefaultStyle("glass");

        MenuActionTarget target = new MenuActionTarget() {
            @Override
            public void onNewGame() {
                menu.showWorkInProgress("New Game");
            }

            @Override
            public void onLoadGame() {
                menu.showWorkInProgress("Load Game");
            }

            @Override
            public void onContinueGame() {
                menu.showWorkInProgress("Continue Game");
            }

            @Override
            public void onOption() {
                menu.showWorkInProgress("Options");
            }

            @Override
            public void onExit() {
                menu.askConfirmation("Vuoi uscire dal gioco?", confirmed -> {
                    if (confirmed) {
                        stop();
                    }
                });
            }
        };

        MenuFacade facade = new MenuFacade(
                new NewGameCommand(target),
                new LoadGameCommand(target),
                new ContinueGameCommand(target),
                new OptionCommand(target),
                new ExitCommand(target)
        );

        menu = new Menu(facade, guiNode);
        menu.setPosition(100, cam.getHeight() - 100);
        menu.showMenu();
    }
}