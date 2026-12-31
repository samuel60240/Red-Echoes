package com.redechoes.ui.menu;

import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.dialog.ConfirmDialog;
import com.redechoes.ui.menu.controller.GameLauncher;
import com.redechoes.ui.menu.controller.InputKeyCapture;
import com.redechoes.ui.menu.controller.MenuController;
import com.redechoes.ui.menu.controller.MenuFacade;
import com.redechoes.ui.menu.controller.commands.BackCommand;
import com.redechoes.ui.menu.controller.commands.Command;
import com.redechoes.ui.menu.view.Menu;
import com.redechoes.ui.menu.view.MenuBackground;
import com.redechoes.ui.menu.view.OptionsMenu;
import com.redechoes.ui.screen.ScreenStack;

/**
 * Builds the main menu and wires its parts. Enable/disable shows or hides the whole menu.
 * Escape goes back one screen while the menu is enabled.
 */
public class MainMenuState extends BaseAppState {

    private static final String BACK_MAPPING = "MainMenuBack";
    private static final String BACKGROUND_IMAGE = "Interface/MainMenu/background.jpg";

    private final ScreenStack screens = new ScreenStack();
    private GameLauncher game;
    private MenuBackground background;
    private InputKeyCapture keyCapture;
    private final Command back = new BackCommand(screens);
    private final ActionListener backListener = (name, isPressed, tpf) -> {
        if (isPressed) {
            back.execute();
        }
    };

    /**
     * Connects the menu to the game. Must be called before the state is attached:
     * the game needs the menu (to hide it) before the menu can get the game.
     */
    public void setGameLauncher(GameLauncher game) {
        this.game = game;
    }

    @Override
    protected void initialize(Application app) {
        if (game == null) {
            throw new IllegalStateException("MainMenuState.setGameLauncher must be called before attaching the state");
        }
        Node guiNode = ((SimpleApplication) app).getGuiNode();
        keyCapture = new InputKeyCapture(app.getInputManager());
        background = new MenuBackground(app.getAssetManager(), BACKGROUND_IMAGE, guiNode,
                app.getCamera().getWidth(), app.getCamera().getHeight());

        MenuController controller = new MenuController(
                screens,
                () -> {
                    OptionsMenu options = new OptionsMenu(back, SettingsInit.facade, guiNode, keyCapture);
                    Vector3f pos = centered(options.getSize());
                    options.setPosition(pos.x, pos.y);
                    return options;
                },
                () -> {
                    ConfirmDialog dialog = new ConfirmDialog("Vuoi uscire dal gioco?", guiNode, app::stop, back);
                    Vector3f pos = centered(dialog.getSize());
                    dialog.setPosition(pos.x, pos.y);
                    return dialog;
                },
                game);

        Menu menu = new Menu(new MenuFacade(controller), guiNode);
        controller.setView(menu);
        // Side panel over the whole height, a little away from the left edge.
        float screenHeight = app.getCamera().getHeight();
        menu.setHeight(screenHeight);
        menu.setPosition(app.getCamera().getWidth() * 0.08f, screenHeight);
        screens.push(menu);
        screens.hideVisible();

        InputManager input = app.getInputManager();
        // Escape now means "back"; by default SimpleApplication closes the game on it.
        if (input.hasMapping(SimpleApplication.INPUT_MAPPING_EXIT)) {
            input.deleteMapping(SimpleApplication.INPUT_MAPPING_EXIT);
        }
        input.addMapping(BACK_MAPPING, new KeyTrigger(KeyInput.KEY_ESCAPE));
    }

    @Override
    protected void cleanup(Application app) {
        keyCapture.cancel();
        app.getInputManager().deleteMapping(BACK_MAPPING);
    }

    @Override
    protected void onEnable() {
        background.show();
        screens.showVisible();
        getApplication().getInputManager().addListener(backListener, BACK_MAPPING);
    }

    @Override
    protected void onDisable() {
        // Nothing may keep listening to the keyboard once the menu is gone
        keyCapture.cancel();
        getApplication().getInputManager().removeListener(backListener);
        screens.hideVisible();
        background.close();
    }

    /** Top-left corner that puts a window of this size in the middle of the screen (Lemur Y is the top edge). */
    private Vector3f centered(Vector3f size) {
        float x = (getApplication().getCamera().getWidth() - size.x) / 2f;
        float y = (getApplication().getCamera().getHeight() + size.y) / 2f;
        return new Vector3f(x, y, 0);
    }
}