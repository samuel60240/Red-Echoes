package com.redechoes;

import com.jme3.app.SimpleApplication;
import com.jme3.bullet.BulletAppState;
import com.jme3.system.AppSettings;
import com.redechoes.game.controller.AreaController;
import com.redechoes.game.controller.CollectibleControl;
import com.redechoes.game.controller.DoorControl;
import com.redechoes.game.controller.GameFacade;
import com.redechoes.game.controller.InGameState;
import com.redechoes.game.controller.InteractionState;
import com.redechoes.game.controller.KeyBindings;
import com.redechoes.game.controller.MapScanner;
import com.redechoes.game.controller.MarkerBehaviourFactory;
import com.redechoes.game.controller.PauseState;
import com.redechoes.game.controller.PlaceholderMarkerParser;
import com.redechoes.game.controller.WorldInitializer;
import com.redechoes.game.model.MarkerType;
import com.redechoes.game.view.HudState;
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
        PlaceholderMarkerParser markerParser = new PlaceholderMarkerParser();
        WorldView worldView = new WorldView(rootNode, assetManager, markerParser::toUserData);
        MarkerBehaviourFactory behaviours = new MarkerBehaviourFactory();
        AreaController areas = new AreaController(worldView, physics, new MapScanner(markerParser), behaviours);
        behaviours.register(MarkerType.DOOR, marker -> new DoorControl(marker, areas::changeArea));
        HudState hud = new HudState(guiNode);
        behaviours.register(MarkerType.EQUIPMENT, marker -> new CollectibleControl(marker, worldView, hud));
        behaviours.register(MarkerType.CLUE, marker -> new CollectibleControl(marker, worldView, hud));
        PlayerCamera playerCamera = new PlayerCamera(cam);
        KeyBindings keys = new KeyBindings();
        InteractionState interaction = new InteractionState(worldView, playerCamera, hud, keys);
        InGameState inGameState = new InGameState(areas, interaction, worldView, physics,
                playerCamera, new MouseCursor(), keys);
        PauseMenu pauseMenu = new PauseMenu(guiNode);
        pauseMenu.setPosition(120, cam.getHeight() - 100);
        PauseState pauseState = new PauseState(inGameState, pauseMenu, menuState);

        WorldInitializer worldInitializer = new WorldInitializer(menuState, inGameState);
        GameFacade game = new GameFacade(DataManager.getInstance(), worldInitializer);
        menuState.setGameLauncher(new GameLauncher(game::newGame, game::continueGame));
        // Physics last: on exit the states are cleaned up in this order, and the game still needs it
        stateManager.attachAll(menuState, hud, interaction, inGameState, pauseState, physics);

    }
}
