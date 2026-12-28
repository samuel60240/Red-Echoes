package com.redechoes.ui.menu;

import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.scene.Node;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.dialog.ConfirmDialog;
import com.redechoes.ui.menu.controller.MenuController;
import com.redechoes.ui.menu.controller.MenuFacade;
import com.redechoes.ui.menu.controller.commands.BackCommand;
import com.redechoes.ui.menu.view.Menu;
import com.redechoes.ui.menu.view.OptionsMenu;
import com.redechoes.ui.screen.ScreenStack;

/**
 * Builds the main menu and wires its parts. Enable/disable shows or hides the whole menu.
 */
public class MainMenuState extends BaseAppState {

    private final ScreenStack screens = new ScreenStack();

    @Override
    protected void initialize(Application app) {
        Node guiNode = ((SimpleApplication) app).getGuiNode();
        float x = 120;
        float y = app.getCamera().getHeight() - 100;

        MenuController controller = new MenuController(
                screens,
                () -> {
                    OptionsMenu options = new OptionsMenu(new BackCommand(screens), SettingsInit.facade, guiNode);
                    options.setPosition(x + 300, y);
                    return options;
                },
                () -> {
                    ConfirmDialog dialog = new ConfirmDialog("Vuoi uscire dal gioco?", guiNode,
                            app::stop, new BackCommand(screens));
                    dialog.setPosition(x + 220, y);
                    return dialog;
                });

        Menu menu = new Menu(new MenuFacade(controller), guiNode);
        controller.setView(menu);
        menu.setPosition(x, y);
        screens.push(menu);
        screens.hideVisible();
    }

    @Override
    protected void cleanup(Application app) {
    }

    @Override
    protected void onEnable() {
        screens.showVisible();
    }

    @Override
    protected void onDisable() {
        screens.hideVisible();
    }
}