package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.jme3.system.AppSettings;
import com.redechoes.menu.view.Menu;
import com.redechoes.options.SettingsInit;
import com.simsilica.lemur.GuiGlobals;

public class Main extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);
        new SettingsInit(this, this.settings);

        Menu menu = new Menu(guiNode, this::stop);
        menu.setPosition(120, cam.getHeight() - 100);
        menu.showMenu();

    }
}
