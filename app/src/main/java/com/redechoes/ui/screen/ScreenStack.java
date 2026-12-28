package com.redechoes.ui.screen;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Stack of screens. The top screen is shown; an overlay also keeps the screen below it visible.
 */
public class ScreenStack {

    private record Entry(Screen screen, boolean overlay) {
    }

    private final Deque<Entry> entries = new ArrayDeque<>();

    /** Hides the current screen and shows the new one on top. */
    public void push(Screen screen) {
        hideVisible();
        entries.push(new Entry(screen, false));
        screen.show();
    }

    /** Shows a screen on top without hiding the current one, e.g. a dialog. */
    public void pushOverlay(Screen screen) {
        setVisibleInputEnabled(false);
        entries.push(new Entry(screen, true));
        screen.show();
    }

    /** Closes the top screen and shows what is under it. The last screen stays. */
    public void pop() {
        if (entries.size() <= 1) {
            return;
        }
        entries.pop().screen().close();
        showVisible();
        entries.peek().screen().setInputEnabled(true);
    }

    /** Shows the top screen and, through overlays, the screens under it. */
    public void showVisible() {
        for (Entry entry : entries) {
            entry.screen().show();
            if (!entry.overlay()) {
                break;
            }
        }
    }

    private void setVisibleInputEnabled(boolean enabled) {
        for (Entry entry : entries) {
            entry.screen().setInputEnabled(enabled);
            if (!entry.overlay()) {
                break;
            }
        }
    }

    /** Hides every screen that is currently visible. */
    public void hideVisible() {
        for (Entry entry : entries) {
            entry.screen().close();
            if (!entry.overlay()) {
                break;
            }
        }
    }
}