package com.redechoes.ui.widget;

import java.util.function.IntConsumer;

/**
 * What a key binding widget may ask for: "give me the next key that is pressed".
 * The view does not know the input system; the implementation lives on the controller side.
 */
public interface KeyCapture {

    /**
     * Waits for the next key press and passes its key code to {@code onKey}.
     * A capture already in progress is cancelled first. Escape cancels.
     */
    void captureNextKey(IntConsumer onKey, Runnable onCancel);

    /** Stops waiting, if waiting. Safe to call at any time. */
    void cancel();
}
