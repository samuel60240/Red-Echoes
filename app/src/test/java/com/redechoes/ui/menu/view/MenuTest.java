package com.redechoes.ui.menu.view;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuTest {

    private Menu menu;

    @BeforeEach
    void setUp() {
        menu = new Menu(null, null);
        assertNotNull(menu);
    }

    @AfterEach
    void tearDown() {
        if (menu != null) {
            assertDoesNotThrow(() -> menu.close());
            menu = null;
        }
    }

    @Test
    void testShowDoesNotThrow() {
        assertDoesNotThrow(() -> menu.show());
    }

    @Test
    void testShowWorkInProgressWithValidFeature() {
        assertDoesNotThrow(() -> menu.showWorkInProgress("Load Game"));
    }

    @Test
    void testShowWorkInProgressWithNullOrEmptyDoesNotThrow() {
        assertDoesNotThrow(() -> {
            menu.showWorkInProgress("");
            menu.showWorkInProgress(null);
        });
    }

}