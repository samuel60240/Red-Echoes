package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.jme3.system.AppSettings;
import com.redechoes.game.controller.GameFacade;
import com.redechoes.game.controller.InGameState;
import com.redechoes.game.controller.WorldInitializer;
import com.redechoes.game.view.WorldView;
import com.redechoes.memory.datamanager.DataManager;
import com.redechoes.menu.controller.MenuState;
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

        Menu menu = new Menu(guiNode, this::stop);
        menu.setPosition(120, cam.getHeight() - 100);

        MenuState menuState = new MenuState(menu);
        InGameState inGameState = new InGameState(new WorldView(rootNode, assetManager));
        WorldInitializer worldInitializer = new WorldInitializer(menuState, inGameState);
        menu.setGameFacade(new GameFacade(DataManager.getInstance(), worldInitializer));

        stateManager.attachAll(menuState, inGameState);

    }
}
