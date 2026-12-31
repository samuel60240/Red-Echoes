package com.redechoes.ui.menu.controller;

import com.redechoes.ui.menu.view.MenuView;
import com.redechoes.ui.screen.Screen;
import com.redechoes.ui.screen.ScreenStack;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Receiver of the main menu commands: decides what each button does.
 */
public class MenuController implements MenuActionTarget {

    private final ScreenStack screens;
    private final Supplier<Screen> optionsFactory;
    private final Supplier<Screen> exitDialogFactory;
    private final GameLauncher game;
    private MenuView view;
    private Screen options;

    public MenuController(ScreenStack screens, Supplier<Screen> optionsFactory,
                          Supplier<Screen> exitDialogFactory, GameLauncher game) {
        this.screens = screens;
        this.optionsFactory = optionsFactory;
        this.exitDialogFactory = exitDialogFactory;
        this.game = Objects.requireNonNull(game, "game");
    }

    /** The view is created after the controller, because it needs the facade built from it. */
    public void setView(MenuView view) {
        this.view = Objects.requireNonNull(view);
    }

    @Override
    public void onNewGame() {
        if (!game.newGame().getAsBoolean()) {
            view().showStatus("Could not start a new game");
        }
    }

    @Override
    public void onLoadGame() {
        view().showStatus("Work in progress: Load Game");
    }

    @Override
    public void onContinueGame() {
        if (!game.continueGame().getAsBoolean()) {
            view().showStatus("No saved game to continue");
        }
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
        screens.pushOverlay(exitDialogFactory.get());
    }

    private MenuView view() {
        if (view == null) {
            throw new IllegalStateException("MenuController.setView was not called");
        }
        return view;
    }
}