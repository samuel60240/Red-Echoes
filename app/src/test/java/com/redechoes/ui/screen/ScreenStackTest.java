package com.redechoes.ui.screen;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScreenStackTest {

    /** Screen that only remembers its state. */
    private static class FakeScreen implements Screen {
        boolean shown;
        boolean inputEnabled = true;

        @Override
        public void show() {
            shown = true;
        }

        @Override
        public void close() {
            shown = false;
        }

        @Override
        public void setInputEnabled(boolean enabled) {
            inputEnabled = enabled;
        }
    }

    private ScreenStack stack;
    private FakeScreen menu;
    private FakeScreen options;
    private FakeScreen dialog;

    @BeforeEach
    void setUp() {
        stack = new ScreenStack();
        menu = new FakeScreen();
        options = new FakeScreen();
        dialog = new FakeScreen();
    }

    @Test
    void pushShowsNewScreenAndHidesPrevious() {
        stack.push(menu);
        stack.push(options);

        assertFalse(menu.shown);
        assertTrue(options.shown);
    }

    @Test
    void popClosesTopAndShowsPrevious() {
        stack.push(menu);
        stack.push(options);
        stack.pop();

        assertFalse(options.shown);
        assertTrue(menu.shown);
    }

    @Test
    void popNeverRemovesLastScreen() {
        stack.push(menu);
        stack.pop();

        assertTrue(menu.shown);
    }

    @Test
    void overlayKeepsScreenBelowVisibleButDisablesItsInput() {
        stack.push(menu);
        stack.pushOverlay(dialog);

        assertTrue(menu.shown);
        assertTrue(dialog.shown);
        assertFalse(menu.inputEnabled);
    }

    @Test
    void poppingOverlayEnablesInputBelow() {
        stack.push(menu);
        stack.pushOverlay(dialog);
        stack.pop();

        assertFalse(dialog.shown);
        assertTrue(menu.shown);
        assertTrue(menu.inputEnabled);
    }

    @Test
    void hideAndShowVisibleIncludeScreenUnderOverlay() {
        stack.push(menu);
        stack.pushOverlay(dialog);

        stack.hideVisible();
        assertFalse(menu.shown);
        assertFalse(dialog.shown);

        stack.showVisible();
        assertTrue(menu.shown);
        assertTrue(dialog.shown);
    }
}