package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.menu.controller.commands.BackCommand;
import com.redechoes.ui.menu.controller.MenuController;
import com.redechoes.ui.menu.controller.MenuFacade;
import com.redechoes.ui.menu.view.Menu;
import com.redechoes.ui.menu.view.OptionsMenu;
import com.redechoes.ui.screen.ScreenStack;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.GuiGlobals;

public class Main extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);
        RedEchoesTheme.initialize();
        new SettingsInit(this, this.settings);

        float x = 120;
        float y = cam.getHeight() - 100;
        ScreenStack screens = new ScreenStack();

        MenuController controller = new MenuController(
                screens,
                () -> {
                    OptionsMenu options = new OptionsMenu(new BackCommand(screens), SettingsInit.facade, guiNode);
                    options.setPosition(x + 300, y);
                    return options;
                },
                this::stop);

        Menu menu = new Menu(new MenuFacade(controller), guiNode);
        controller.setView(menu);
        menu.setPosition(x, y);
        screens.push(menu);
    }
}
