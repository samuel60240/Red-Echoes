package com.redechoes.menu.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuCommandsTest {

    
    interface MenuActionTarget {
        void onNewGame();
        void onLoadGame();
        void onContinueGame();
        void onOption();
        void onExit();
    }

    private static class FakeTarget implements MenuActionTarget {
        int newGameCount = 0;
        int loadGameCount = 0;
        int continueGameCount = 0;
        int optionCount = 0;
        int exitCount = 0;

        @Override public void onNewGame() { newGameCount++; }
        @Override public void onLoadGame() { loadGameCount++; }
        @Override public void onContinueGame() { continueGameCount++; }
        @Override public void onOption() { optionCount++; }
        @Override public void onExit() { exitCount++; }
    }

    private FakeTarget target;

    @BeforeEach
    void setUp() {
        target = new FakeTarget();
        assertNotNull(target);
    }

    @AfterEach
    void tearDown() {
        target = null;
    }

    @Test
    void testNewGameCommandExecute() {
        Command cmd = new NewGameCommand(target);
        cmd.execute();
        assertEquals(1, target.newGameCount);
    }

    @Test
    void testLoadGameCommandExecute() {
        Command cmd = new LoadGameCommand(target);
        cmd.execute();
        assertEquals(1, target.loadGameCount);
    }

    @Test
    void testContinueGameCommandExecute() {
        Command cmd = new ContinueGameCommand(target);
        cmd.execute();
        assertEquals(1, target.continueGameCount);
    }

    @Test
    void testOptionCommandExecute() {
        Command cmd = new OptionCommand(target);
        cmd.execute();
        assertEquals(1, target.optionCount);
    }

    @Test
    void testExitCommandExecute() {
        Command cmd = new ExitCommand(target);
        cmd.execute();
        assertEquals(1, target.exitCount);
    }
}
