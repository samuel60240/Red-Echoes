package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.menu.MainMenuState;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.GuiGlobals;

public class Main extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);
        RedEchoesTheme.initialize();
        new SettingsInit(this, this.settings);

        stateManager.attach(new MainMenuState());
    }
}
