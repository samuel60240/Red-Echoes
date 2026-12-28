package com.redechoes.game.view;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class MouseCursorTest {

    /** Counts the requests like Lemur: the cursor is visible while at least one is active. */
    static class CountingCursor {
        int requests = 1; // visible at startup

        boolean isVisible() {
            return requests > 0;
        }

        void request(boolean visible) {
            requests = visible ? requests + 1 : Math.max(0, requests - 1);
        }
    }

    private CountingCursor cursor;
    private MouseCursor mouseCursor;

    @BeforeEach
    void setUp() {
        cursor = new CountingCursor();
        mouseCursor = new MouseCursor(cursor::isVisible, cursor::request);
    }

    @Test
    @DisplayName("TC01 - hide and show change the visibility of the cursor")
    void tc01_hideAndShow_changeVisibility() {
        // act + assert
        mouseCursor.hide();
        assertFalse(cursor.isVisible());

        mouseCursor.show();
        assertTrue(cursor.isVisible());
    }

    @Test
    @DisplayName("TC02 - one hide is enough after showing the cursor twice")
    void tc02_hide_afterRepeatedShow() {
        // arrange: pausing and then leaving the game both show the cursor
        mouseCursor.hide();
        mouseCursor.show();
        mouseCursor.show();

        // act
        mouseCursor.hide();

        // assert
        assertFalse(cursor.isVisible());
    }
}
