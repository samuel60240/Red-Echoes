package com.redechoes.ui.menu.controller;

import java.util.function.BooleanSupplier;

/**
 * What the main menu needs from the game: start a new game or continue the last one.
 * Each action returns false when the game could not start (the menu then stays visible).
 * The menu does not depend on the game classes; Main builds this from the game facade:
 * {@code new GameLauncher(game::newGame, game::continueGame)}.
 */
public record GameLauncher(BooleanSupplier newGame, BooleanSupplier continueGame) {

    /** Placeholder while the game is not connected: every action fails. */
    public static final GameLauncher NOT_AVAILABLE = new GameLauncher(() -> false, () -> false);
}
