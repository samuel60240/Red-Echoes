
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

import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.Insets3f;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.component.QuadBackgroundComponent;
import com.simsilica.lemur.style.BaseStyles;
import com.simsilica.lemur.style.Styles;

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

        GuiGlobals.initialize(this);
        BaseStyles.loadGlassStyle();

        Styles styles = GuiGlobals.getInstance().getStyles();

// Palette Red Echoes
        ColorRGBA panelBg = new ColorRGBA(0.06f, 0.06f, 0.08f, 0.82f);      // Antracite scuro semi-trasparente
        ColorRGBA buttonBg = new ColorRGBA(0.14f, 0.12f, 0.14f, 0.90f);     // Grigio-scuro caldo
        ColorRGBA buttonAccent = new ColorRGBA(0.65f, 0.12f, 0.15f, 0.95f); // Rosso cremisi per Exit/accenti
        ColorRGBA textLight = new ColorRGBA(0.93f, 0.91f, 0.90f, 1.0f);     // Bianco sporco caldo
        ColorRGBA titleRed = new ColorRGBA(0.85f, 0.18f, 0.20f, 1.0f);      // Rosso titolo

// Stile generale "glass" personalizzato
        styles.getSelector("glass").set("fontSize", 18);

// Contenitore del menu
        var containerSelector = styles.getSelector(Container.ELEMENT_ID, "glass");
        containerSelector.set("background", new QuadBackgroundComponent(panelBg));
        containerSelector.set("insets", new Insets3f(18, 22, 18, 22));

// Etichette (titolo e stato)
        var labelSelector = styles.getSelector(Label.ELEMENT_ID, "glass");
        labelSelector.set("color", textLight);
        labelSelector.set("insets", new Insets3f(4, 4, 8, 4));

// Pulsanti standard
        var buttonSelector = styles.getSelector(Button.ELEMENT_ID, "glass");
        buttonSelector.set("color", textLight);
        buttonSelector.set("background", new QuadBackgroundComponent(buttonBg));
        buttonSelector.set("insets", new Insets3f(8, 16, 8, 16));
        buttonSelector.set("preferredSize", new Vector3f(220, 42, 0));

// Variante opzionale "danger" (es. per il pulsante Exit)
        var dangerSelector = styles.getSelector(Button.ELEMENT_ID, "danger");
        dangerSelector.set("color", textLight);
        dangerSelector.set("background", new QuadBackgroundComponent(buttonAccent));
        dangerSelector.set("insets", new Insets3f(8, 16, 8, 16));
        dangerSelector.set("preferredSize", new Vector3f(220, 42, 0));

        styles.setDefaultStyle("glass");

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