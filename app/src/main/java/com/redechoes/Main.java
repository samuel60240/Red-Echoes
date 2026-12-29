package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.jme3.bullet.BulletAppState;
import com.jme3.system.AppSettings;
import com.redechoes.game.controller.GameFacade;
import com.redechoes.game.controller.InGameState;
import com.redechoes.game.controller.KeyBindings;
import com.redechoes.game.controller.PauseState;
import com.redechoes.game.controller.WorldInitializer;
import com.redechoes.game.view.MouseCursor;
import com.redechoes.game.view.PauseMenu;
import com.redechoes.game.view.PlayerCamera;
import com.redechoes.game.view.WorldView;
import com.redechoes.memory.datamanager.DataManager;
import com.redechoes.options.SettingsInit;
import com.redechoes.ui.menu.MainMenuState;
import com.redechoes.ui.menu.controller.GameLauncher;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.GuiGlobals;
import java.nio.file.Path;

public class Main extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        GuiGlobals.initialize(this);
        RedEchoesTheme.initialize();
        new SettingsInit(this, this.settings);

        // The game has its own camera, and Esc must not close the application
        flyCam.setEnabled(false);
        inputManager.deleteMapping(INPUT_MAPPING_EXIT);

        DataManager.setSaveDirectory(Path.of("saves"));

        MainMenuState menuState = new MainMenuState();
        BulletAppState physics = new BulletAppState();
        physics.setEnabled(false);
        InGameState inGameState = new InGameState(new WorldView(rootNode, assetManager), physics,
                new PlayerCamera(cam), new MouseCursor(), new KeyBindings());
        PauseMenu pauseMenu = new PauseMenu(guiNode);
        pauseMenu.setPosition(120, cam.getHeight() - 100);
        PauseState pauseState = new PauseState(inGameState, pauseMenu, menuState);

        WorldInitializer worldInitializer = new WorldInitializer(menuState, inGameState);
        GameFacade game = new GameFacade(DataManager.getInstance(), worldInitializer);
        menuState.setGameLauncher(new GameLauncher(game::newGame, game::continueGame));
        // Physics last: on exit the states are cleaned up in this order, and the game still needs it
        stateManager.attachAll(menuState, inGameState, pauseState, physics);

    }
}
