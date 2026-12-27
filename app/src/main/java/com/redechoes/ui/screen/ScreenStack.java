package com.redechoes.ui.screen;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Stack of screens. Only the top screen is shown.
 */
public class ScreenStack {

    private final Deque<Screen> screens = new ArrayDeque<>();

    /** Hides the current screen and shows the new one on top. */
    public void push(Screen screen) {
        Screen top = screens.peek();
        if (top != null) {
            top.close();
        }
        screens.push(screen);
        screen.show();
    }

    /** Closes the top screen and shows the previous one. The last screen stays. */
    public void pop() {
        if (screens.size() <= 1) {
            return;
        }
        screens.pop().close();
        screens.peek().show();
    }

    public Screen peek() {
        return screens.peek();
    }

    public int size() {
        return screens.size();
    }
}