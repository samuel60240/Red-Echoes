package com.redechoes.game.controller;

import com.redechoes.game.view.MouseCursor;

/** Fake cursor for tests: remembers if it is visible, without Lemur. */
class FakeMouseCursor extends MouseCursor {

    boolean visible = true;

    @Override
    public void show() {
        visible = true;
    }

    @Override
    public void hide() {
        visible = false;
    }
}
