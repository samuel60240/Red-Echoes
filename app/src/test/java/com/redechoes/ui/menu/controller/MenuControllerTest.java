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

    @BeforeEach
    void setUp() {
        stack = new ScreenStack();
        menu = new FakeScreen();
        options = new FakeScreen();
        dialog = new FakeScreen();
        statuses = new ArrayList<>();
        optionsCreated = 0;

        controller = new MenuController(stack, () -> {
            optionsCreated++;
            return options;
        }, () -> dialog);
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

    @Test
    void unfinishedButtonsShowWorkInProgress() {
        controller.onNewGame();
        controller.onLoadGame();
        controller.onContinueGame();

        assertEquals(List.of("New Game", "Load Game", "Continue Game"), statuses);
    }

    @Test
    void missingViewFailsWithClearMessage() {
        MenuController noView = new MenuController(stack, () -> options, () -> dialog);

        assertThrows(IllegalStateException.class, noView::onNewGame);
    }
}