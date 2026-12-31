package com.redechoes.ui.menu.controller;

import com.redechoes.ui.menu.controller.commands.Command;
import com.redechoes.ui.menu.controller.MenuFacade;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuFacadeTest {

    private static class SpyCommand implements Command {
        private int executionCount = 0;

        @Override
        public void execute() {
            executionCount++;
        }

        int getExecutionCount() {
            return executionCount;
        }
    }

    private SpyCommand newGameCmd;
    private SpyCommand loadGameCmd;
    private SpyCommand continueGameCmd;
    private SpyCommand optionCmd;
    private SpyCommand exitCmd;
    private MenuFacade facade;

    @BeforeEach
    void setUp() {
        newGameCmd = new SpyCommand();
        loadGameCmd = new SpyCommand();
        continueGameCmd = new SpyCommand();
        optionCmd = new SpyCommand();
        exitCmd = new SpyCommand();

        facade = new MenuFacade(
            newGameCmd,
            loadGameCmd,
            continueGameCmd,
            optionCmd,
            exitCmd
        );

        assertNotNull(facade);
        assertEquals(0, newGameCmd.getExecutionCount());
        assertEquals(0, loadGameCmd.getExecutionCount());
        assertEquals(0, continueGameCmd.getExecutionCount());
        assertEquals(0, optionCmd.getExecutionCount());
        assertEquals(0, exitCmd.getExecutionCount());
    }

    @AfterEach
    void tearDown() {
        facade = null;
        newGameCmd = null;
        loadGameCmd = null;
        continueGameCmd = null;
        optionCmd = null;
        exitCmd = null;
    }

    @Test
    void testNewGameButtonExecutesOnlyNewGameCommand() {
        facade.NewGameButton();

        assertEquals(1, newGameCmd.getExecutionCount());
        assertEquals(0, loadGameCmd.getExecutionCount());
        assertEquals(0, continueGameCmd.getExecutionCount());
        assertEquals(0, optionCmd.getExecutionCount());
        assertEquals(0, exitCmd.getExecutionCount());
    }

    @Test
    void testLoadGameButtonExecutesOnlyLoadGameCommand() {
        facade.LoadGameButton();

        assertEquals(1, loadGameCmd.getExecutionCount());
        assertEquals(0, newGameCmd.getExecutionCount());
        assertEquals(0, continueGameCmd.getExecutionCount());
        assertEquals(0, optionCmd.getExecutionCount());
        assertEquals(0, exitCmd.getExecutionCount());
    }

    @Test
    void testContinueGameButtonExecutesOnlyContinueGameCommand() {
        facade.ContinueGameButton();

        assertEquals(1, continueGameCmd.getExecutionCount());
        assertEquals(0, newGameCmd.getExecutionCount());
        assertEquals(0, loadGameCmd.getExecutionCount());
        assertEquals(0, optionCmd.getExecutionCount());
        assertEquals(0, exitCmd.getExecutionCount());
    }

    @Test
    void testOptionButtonExecutesOnlyOptionCommand() {
        facade.OptionButton();

        assertEquals(1, optionCmd.getExecutionCount());
        assertEquals(0, newGameCmd.getExecutionCount());
        assertEquals(0, loadGameCmd.getExecutionCount());
        assertEquals(0, continueGameCmd.getExecutionCount());
        assertEquals(0, exitCmd.getExecutionCount());
    }

    @Test
    void testExitButtonExecutesOnlyExitCommand() {
        facade.ExitButton();

        assertEquals(1, exitCmd.getExecutionCount());
        assertEquals(0, newGameCmd.getExecutionCount());
        assertEquals(0, loadGameCmd.getExecutionCount());
        assertEquals(0, continueGameCmd.getExecutionCount());
        assertEquals(0, optionCmd.getExecutionCount());
    }

    @Test
    void testRepeatedNewGameButtonCallsCommandTwice() {
        facade.NewGameButton();
        facade.NewGameButton();

        assertEquals(2, newGameCmd.getExecutionCount());
        assertEquals(0, loadGameCmd.getExecutionCount());
        assertEquals(0, continueGameCmd.getExecutionCount());
        assertEquals(0, optionCmd.getExecutionCount());
        assertEquals(0, exitCmd.getExecutionCount());
    }
}
