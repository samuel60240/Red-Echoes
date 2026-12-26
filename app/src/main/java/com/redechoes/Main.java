package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.jme3.system.AppSettings;
import com.redechoes.game.GameFacade;
import com.redechoes.game.WorldInitializer;
import com.redechoes.memory.datamanager.DataManager;
import com.redechoes.menu.view.Menu;
import com.redechoes.options.SettingsInit;
import com.simsilica.lemur.GuiGlobals;
import java.nio.file.Path;

public class Main extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);
        new SettingsInit(this, this.settings);

        DataManager.setSaveDirectory(Path.of("saves"));
        GameFacade gameFacade = new GameFacade(DataManager.getInstance(), new WorldInitializer());

        Menu menu = new Menu(guiNode, this::stop);
        menu.setGameFacade(gameFacade);
        menu.setPosition(120, cam.getHeight() - 100);
        menu.showMenu();

    }
}
