package com.redechoes.menu.view;

import com.redechoes.menu.controller.MenuFacade;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MenuTest {

    private Menu menu;

    @BeforeEach
    void setUp() {
        // Adatta il costruttore quando definirete la firma finale di Menu (es. new Menu(facade, ...))
        menu = new Menu(null);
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
    void testShowMenuDoesNotThrow() {
        assertDoesNotThrow(() -> menu.showMenu());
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

    @Test
    void testAskConfirmationCallbackContract() {
        AtomicReference<Boolean> answer = new AtomicReference<>();
        assertDoesNotThrow(() -> menu.askConfirmation("Confermi?", answer::set));
    }
}
