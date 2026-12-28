package com.redechoes.game.view;

import com.simsilica.lemur.GuiGlobals;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Shows or hides the mouse cursor through Lemur, which also turns the clicks on the GUI on and off.
 * While the cursor is hidden, jME captures the mouse, so it can keep moving past the window border.
 */
public class MouseCursor {

    private final BooleanSupplier visibleNow;
    private final Consumer<Boolean> visibleRequest;

    public MouseCursor() {
        this(() -> GuiGlobals.getInstance().isCursorEventsEnabled(),
                visible -> GuiGlobals.getInstance().setCursorEventsEnabled(visible));
    }

    /** Lets the tests replace Lemur. */
    MouseCursor(BooleanSupplier visibleNow, Consumer<Boolean> visibleRequest) {
        this.visibleNow = visibleNow;
        this.visibleRequest = visibleRequest;
    }

    public void show() {
        setVisible(true);
    }

    public void hide() {
        setVisible(false);
    }

    /** Lemur counts the requests, so asking twice to show the cursor would need two requests to hide it. */
    private void setVisible(boolean visible) {
        if (visibleNow.getAsBoolean() != visible) {
            visibleRequest.accept(visible);
        }
    }
}
