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
import com.redechoes.ui.menu.controller.MenuController;
import com.redechoes.ui.menu.controller.MenuFacade;
import com.redechoes.ui.menu.controller.commands.BackCommand;
import com.redechoes.ui.menu.controller.commands.Command;
import com.redechoes.ui.menu.view.Menu;
import com.redechoes.ui.menu.view.OptionsMenu;
import com.redechoes.ui.screen.ScreenStack;

/**
 * Builds the main menu and wires its parts. Enable/disable shows or hides the whole menu.
 * Escape goes back one screen while the menu is enabled.
 */
public class MainMenuState extends BaseAppState {

    private static final String BACK_MAPPING = "MainMenuBack";

    private final ScreenStack screens = new ScreenStack();
    private final Command back = new BackCommand(screens);
    private final ActionListener backListener = (name, isPressed, tpf) -> {
        if (isPressed) {
            back.execute();
        }
    };

    @Override
    protected void initialize(Application app) {
        Node guiNode = ((SimpleApplication) app).getGuiNode();

        MenuController controller = new MenuController(
                screens,
                () -> {
                    OptionsMenu options = new OptionsMenu(back, SettingsInit.facade, guiNode);
                    Vector3f pos = centered(options.getSize());
                    options.setPosition(pos.x, pos.y);
                    return options;
                },
                () -> {
                    ConfirmDialog dialog = new ConfirmDialog("Vuoi uscire dal gioco?", guiNode, app::stop, back);
                    Vector3f pos = centered(dialog.getSize());
                    dialog.setPosition(pos.x, pos.y);
                    return dialog;
                });

        Menu menu = new Menu(new MenuFacade(controller), guiNode);
        controller.setView(menu);
        Vector3f pos = centered(menu.getSize());
        menu.setPosition(pos.x, pos.y);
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
        app.getInputManager().deleteMapping(BACK_MAPPING);
    }

    @Override
    protected void onEnable() {
        screens.showVisible();
        getApplication().getInputManager().addListener(backListener, BACK_MAPPING);
    }

    @Override
    protected void onDisable() {
        getApplication().getInputManager().removeListener(backListener);
        screens.hideVisible();
    }

    /** Top-left corner that puts a window of this size in the middle of the screen (Lemur Y is the top edge). */
    private Vector3f centered(Vector3f size) {
        float x = (getApplication().getCamera().getWidth() - size.x) / 2f;
        float y = (getApplication().getCamera().getHeight() + size.y) / 2f;
        return new Vector3f(x, y, 0);
    }
}