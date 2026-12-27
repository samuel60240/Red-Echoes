package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.redechoes.ui.menu.view.Menu;
import com.redechoes.ui.screen.ScreenStack;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.GuiGlobals;

public class Main extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);
        RedEchoesTheme.initialize();
        new SettingsInit(this, this.settings);

        ScreenStack screens = new ScreenStack();
        Menu menu = new Menu(guiNode, screens, this::stop);
        menu.setPosition(120, cam.getHeight() - 100);
        screens.push(menu);

    }
}