package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.menu.MainMenuState;
import com.redechoes.ui.menu.controller.GameLauncher;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.GuiGlobals;

public class Main extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);
        RedEchoesTheme.initialize();
        new SettingsInit(this, this.settings);

        MainMenuState menu = new MainMenuState();
        menu.setGameLauncher(GameLauncher.NOT_AVAILABLE); // replaced by the real game when main is merged
        stateManager.attach(menu);
    }
}
