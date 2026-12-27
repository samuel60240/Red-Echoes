package com.redechoes.ui.menu.controller;

import com.redechoes.ui.menu.view.MenuView;
import com.redechoes.ui.screen.Screen;
import com.redechoes.ui.screen.ScreenStack;
import java.util.function.Supplier;

/**
 * Receiver of the main menu commands: decides what each button does.
 */
public class MenuController implements MenuActionTarget {

    private final ScreenStack screens;
    private final Supplier<Screen> optionsFactory;
    private final Runnable exitApp;
    private MenuView view;
    private Screen options;

    public MenuController(ScreenStack screens, Supplier<Screen> optionsFactory, Runnable exitApp) {
        this.screens = screens;
        this.optionsFactory = optionsFactory;
        this.exitApp = exitApp;
    }

    /** The view is created after the controller, because it needs the facade built from it. */
    public void setView(MenuView view) {
        this.view = view;
    }

    @Override
    public void onNewGame() {
        view.showWorkInProgress("New Game");
    }

    @Override
    public void onLoadGame() {
        view.showWorkInProgress("Load Game");
    }

    @Override
    public void onContinueGame() {
        view.showWorkInProgress("Continue Game");
    }

    @Override
    public void onOption() {
        if (options == null) {
            options = optionsFactory.get();
        }
        screens.push(options);
    }

    @Override
    public void onExit() {
        view.askConfirmation("Vuoi uscire dal gioco?", confirmed -> {
            if (confirmed) {
                exitApp.run();
            }
        });
    }
}