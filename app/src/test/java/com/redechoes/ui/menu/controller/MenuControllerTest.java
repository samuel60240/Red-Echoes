package com.redechoes.ui.menu.controller;

import com.redechoes.ui.screen.Screen;
import com.redechoes.ui.screen.ScreenStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MenuControllerTest {

    private static class FakeScreen implements Screen {
        boolean shown;

        @Override
        public void show() {
            shown = true;
        }

        @Override
        public void close() {
            shown = false;
        }
    }

    private ScreenStack stack;
    private FakeScreen menu;
    private int optionsCreated;
    private FakeScreen options;
    private FakeScreen dialog;
    private List<String> statuses;
    private MenuController controller;
    private int newGameCalls;
    private int continueCalls;
    private boolean gameStarts;

    @BeforeEach
    void setUp() {
        stack = new ScreenStack();
        menu = new FakeScreen();
        options = new FakeScreen();
        dialog = new FakeScreen();
        statuses = new ArrayList<>();
        optionsCreated = 0;
        newGameCalls = 0;
        continueCalls = 0;
        gameStarts = true;

        controller = new MenuController(stack, () -> {
            optionsCreated++;
            return options;
        }, () -> dialog, fakeGame());
        controller.setView(statuses::add);
        stack.push(menu);
    }

    @Test
    void optionReplacesMenuWithOptions() {
        controller.onOption();

        assertTrue(options.shown);
        assertFalse(menu.shown);
    }

    @Test
    void optionsScreenIsCreatedOnce() {
        controller.onOption();
        stack.pop();
        controller.onOption();

        assertEquals(1, optionsCreated);
    }

    @Test
    void exitShowsDialogOverMenu() {
        controller.onExit();

        assertTrue(dialog.shown);
        assertTrue(menu.shown);
    }

    /** Game that counts the calls and starts or fails depending on gameStarts. */
    private GameLauncher fakeGame() {
        return new GameLauncher(
                () -> { newGameCalls++; return gameStarts; },
                () -> { continueCalls++; return gameStarts; });
    }

    @Test
    void newGameStartsTheGame() {
        controller.onNewGame();

        assertEquals(1, newGameCalls);
        assertTrue(statuses.isEmpty());
    }

    @Test
    void continueStartsTheLastGame() {
        controller.onContinueGame();

        assertEquals(1, continueCalls);
        assertTrue(statuses.isEmpty());
    }

    @Test
    void failedStartIsShownInTheMenu() {
        gameStarts = false;

        controller.onNewGame();
        controller.onContinueGame();

        assertEquals(List.of("Could not start a new game", "No saved game to continue"), statuses);
    }

    @Test
    void loadIsStillWorkInProgress() {
        controller.onLoadGame();

        assertEquals(List.of("Work in progress: Load Game"), statuses);
    }

    @Test
    void gameIsRequired() {
        assertThrows(NullPointerException.class, () -> new MenuController(stack, () -> options, () -> dialog, null));
    }

    @Test
    void missingViewFailsWithClearMessage() {
        MenuController noView = new MenuController(stack, () -> options, () -> dialog, fakeGame());

        assertThrows(IllegalStateException.class, noView::onLoadGame);
    }
}