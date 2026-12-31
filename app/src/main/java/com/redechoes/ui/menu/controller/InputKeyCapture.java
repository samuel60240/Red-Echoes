package com.redechoes.ui.menu.controller;

import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.RawInputListener;
import com.jme3.input.event.JoyAxisEvent;
import com.jme3.input.event.JoyButtonEvent;
import com.jme3.input.event.KeyInputEvent;
import com.jme3.input.event.MouseButtonEvent;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.input.event.TouchEvent;
import com.redechoes.ui.widget.KeyCapture;
import java.util.function.IntConsumer;

/**
 * The only place that listens to the raw keyboard for key binding.
 * At most one capture at a time; the owner cancels it when the menu closes.
 */
public class InputKeyCapture implements KeyCapture, RawInputListener {

    private final InputManager input;
    private IntConsumer onKey;
    private Runnable onCancel;

    public InputKeyCapture(InputManager input) {
        this.input = input;
    }

    @Override
    public void captureNextKey(IntConsumer onKey, Runnable onCancel) {
        cancel();
        this.onKey = onKey;
        this.onCancel = onCancel;
        input.addRawInputListener(this);
    }

    @Override
    public void cancel() {
        Runnable cancelled = onCancel;
        stop();
        if (cancelled != null) {
            cancelled.run();
        }
    }

    private void stop() {
        if (onKey != null) {
            input.removeRawInputListener(this);
        }
        onKey = null;
        onCancel = null;
    }

    /** The event is consumed so the key does nothing else (Escape does not close the window). */
    @Override
    public void onKeyEvent(KeyInputEvent evt) {
        if (onKey == null || !evt.isPressed() || evt.isRepeating()) {
            return;
        }
        evt.setConsumed();
        if (evt.getKeyCode() == KeyInput.KEY_ESCAPE) {
            cancel();
            return;
        }
        IntConsumer done = onKey;
        stop();
        done.accept(evt.getKeyCode());
    }

    @Override public void beginInput() { }
    @Override public void endInput() { }
    @Override public void onJoyAxisEvent(JoyAxisEvent evt) { }
    @Override public void onJoyButtonEvent(JoyButtonEvent evt) { }
    @Override public void onMouseMotionEvent(MouseMotionEvent evt) { }
    @Override public void onMouseButtonEvent(MouseButtonEvent evt) { }
    @Override public void onTouchEvent(TouchEvent evt) { }
}
