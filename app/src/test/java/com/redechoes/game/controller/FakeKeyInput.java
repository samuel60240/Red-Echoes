package com.redechoes.game.controller;

import com.jme3.input.InputManager;
import com.jme3.input.RawInputListener;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;
import com.jme3.input.event.KeyInputEvent;

import java.util.ArrayDeque;
import java.util.Queue;

/** Fake keyboard for tests: the keys are sent to a real InputManager, without a window. */
class FakeKeyInput extends DummyKeyInput {

    private final Queue<KeyInputEvent> events = new ArrayDeque<>();
    private RawInputListener listener;

    InputManager newInputManager() {
        initialize();
        DummyMouseInput mouse = new DummyMouseInput();
        mouse.initialize();
        return new InputManager(mouse, this, null, null);
    }

    void press(int keyCode) {
        events.add(new KeyInputEvent(keyCode, '\0', true, false));
    }

    void release(int keyCode) {
        events.add(new KeyInputEvent(keyCode, '\0', false, false));
    }

    @Override
    public void setInputListener(RawInputListener newListener) {
        listener = newListener;
    }

    /** Called by the InputManager: key events are only accepted at this time. */
    @Override
    public void update() {
        while (!events.isEmpty()) {
            listener.onKeyEvent(events.poll());
        }
    }
}
