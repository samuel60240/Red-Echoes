package com.redechoes.game;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jme3.math.Vector3f;
import com.redechoes.game.model.GameState;
import com.redechoes.memory.datamanager.DataManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class GameFacadeTest {

    @TempDir
    Path saveDir;

    private FakeWorldInitializer world;

    /** Finto WorldInitializer: non avvia niente, si segna solo con cosa è stato chiamato. */
    static class FakeWorldInitializer extends WorldInitializer {
        int calls = 0;
        GameState received;

        @Override
        public void init(GameState state) {
            calls++;
            received = state;
        }
    }

    @BeforeEach
    void setUp() {
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        world = new FakeWorldInitializer();
    }

    private GameFacade newFacade() {
        return new GameFacade(DataManager.getInstance(), world);
    }

    private JsonObject readFile(int id) throws Exception {
        String content = Files.readString(saveDir.resolve("save_" + id + ".json"));
        return JsonParser.parseString(content).getAsJsonObject();
    }

    // ---------- Caso normale ----------

    @Test
    @DisplayName("TC01 - newGame() returns true and creates one new save")
    void tc01_newGame_returnsTrueAndCreatesOneSave() {
        // arrange
        GameFacade facade = newFacade();

        // act
        boolean result = facade.newGame();

        // assert
        assertTrue(result);
        assertEquals(1, DataManager.getInstance().getSaveCount());
    }

    @Test
    @DisplayName("TC02 - the new save becomes the current save")
    void tc02_newGame_newSaveIsCurrent() {
        // act
        newFacade().newGame();

        // assert
        DataManager manager = DataManager.getInstance();
        assertNotEquals(-1, manager.getCurrentSave());
        assertTrue(manager.exists(manager.getCurrentSave()));
    }

    @Test
    @DisplayName("TC03 - the save file contains the default values of a new game")
    void tc03_newGame_fileHasDefaultValues() throws Exception {
        // act
        newFacade().newGame();

        // assert
        JsonObject file = readFile(DataManager.getInstance().getCurrentSave());
        JsonObject posizione = file.getAsJsonObject("posizione");
        assertEquals(0f, posizione.get("x").getAsFloat());
        assertEquals(0f, posizione.get("y").getAsFloat());
        assertEquals(0f, posizione.get("z").getAsFloat());
        assertEquals(0, file.getAsJsonArray("inventario").size());
        assertEquals(1, file.get("capitolo").getAsInt());
        assertEquals(0, file.getAsJsonArray("indizi").size());
    }

    @Test
    @DisplayName("TC04 - the world is started once, with the default GameState")
    void tc04_newGame_startsWorldOnceWithDefaultState() {
        // act
        newFacade().newGame();

        // assert
        assertEquals(1, world.calls);
        assertNotNull(world.received);
        assertEquals(new Vector3f(0f, 0f, 0f), world.received.getPosizione());
        assertEquals(1, world.received.getCapitolo());
    }

    @Test
    @DisplayName("TC05 - after newGame(), Continue picks the new game")
    void tc05_newGame_isPickedByLoadLastSave() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int oldId = manager.createSave();
        GameFacade facade = newFacade();
        facade.newGame();
        int newId = manager.getCurrentSave();

        // act
        manager.loadLastSave();

        // assert
        assertNotEquals(oldId, newId);
        assertEquals(newId, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC06 - two new games create two different saves")
    void tc06_twoNewGames_createTwoSaves() {
        // arrange
        GameFacade facade = newFacade();
        DataManager manager = DataManager.getInstance();

        // act
        facade.newGame();
        int firstId = manager.getCurrentSave();
        facade.newGame();
        int secondId = manager.getCurrentSave();

        // assert
        assertNotEquals(firstId, secondId);
        assertEquals(2, manager.getSaveCount());
        assertTrue(Files.exists(saveDir.resolve("save_" + firstId + ".json")));
        assertTrue(Files.exists(saveDir.resolve("save_" + secondId + ".json")));
    }

    // ---------- Errore ----------

    @Test
    @DisplayName("TC07 - if the save fails, newGame() returns false and the world is not started")
    void tc07_saveFails_returnsFalseAndWorldNotStarted() throws Exception {
        // arrange: la "cartella" dei salvataggi è un file normale, quindi non si può scrivere
        Path notADirectory = Files.createFile(saveDir.resolve("not-a-directory"));
        DataManager.reset();
        DataManager.setSaveDirectory(notADirectory);
        GameFacade facade = newFacade();

        // act
        boolean result = assertDoesNotThrow(facade::newGame);

        // assert
        assertFalse(result);
        assertEquals(0, world.calls);
        assertEquals(0, DataManager.getInstance().getSaveCount());
    }

    @Test
    @DisplayName("TC08 - if the save directory is not set, newGame() returns false and the world is not started")
    void tc08_saveDirectoryNotSet_returnsFalseAndWorldNotStarted() {
        // arrange
        DataManager.reset();
        DataManager.setSaveDirectory(null);
        GameFacade facade = newFacade();

        // act
        boolean result = assertDoesNotThrow(facade::newGame);

        // assert
        assertFalse(result);
        assertEquals(0, world.calls);
        assertEquals(0, DataManager.getInstance().getSaveCount());
    }
}
