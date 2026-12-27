package com.redechoes.game.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jme3.math.Vector3f;
import com.redechoes.game.model.Area;
import com.redechoes.game.model.GameState;
import com.redechoes.game.model.SaveInfo;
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

    // ---------- Continue and Load ----------

    private JsonObject gameData(int chapter, Area area) {
        GameState state = new GameState.Builder().capitolo(chapter).area(area).build();
        return new Gson().toJsonTree(state).getAsJsonObject();
    }

    private DataManager restart() {
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        return DataManager.getInstance();
    }

    @Test
    @DisplayName("TC09 - newGame() stores the OPEN_WORLD area")
    void tc09_newGame_storesDefaultArea() throws Exception {
        // act
        newFacade().newGame();

        // assert
        JsonObject file = readFile(DataManager.getInstance().getCurrentSave());
        assertEquals("OPEN_WORLD", file.get("area").getAsString());
    }

    @Test
    @DisplayName("TC10 - continueGame() starts the world with the last used save and selects it")
    void tc10_continueGame_startsLastUsedSave() {
        // arrange
        DataManager before = DataManager.getInstance();
        int first = before.createSave(gameData(2, Area.LABORATORY));
        before.createSave(gameData(3, Area.OPEN_WORLD));
        before.selectSave(first);
        DataManager manager = restart();

        // act
        boolean result = newFacade().continueGame();

        // assert
        assertTrue(result);
        assertEquals(1, world.calls);
        assertEquals(2, world.received.getCapitolo());
        assertEquals(Area.LABORATORY, world.received.getArea());
        assertEquals(first, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC11 - continueGame() without saves returns false and the world is not started")
    void tc11_continueGame_withoutSaves() {
        // act
        boolean result = newFacade().continueGame();

        // assert
        assertFalse(result);
        assertEquals(0, world.calls);
    }

    @Test
    @DisplayName("TC12 - loadGame(id) starts the world with the chosen save and selects it")
    void tc12_loadGame_startsChosenSave() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int chosen = manager.createSave(gameData(2, Area.LABORATORY));
        manager.createSave(gameData(3, Area.OPEN_WORLD));

        // act
        boolean result = newFacade().loadGame(chosen);

        // assert
        assertTrue(result);
        assertEquals(1, world.calls);
        assertEquals(2, world.received.getCapitolo());
        assertEquals(Area.LABORATORY, world.received.getArea());
        assertEquals(chosen, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC13 - loadGame(id) with an unknown id returns false and keeps the selection")
    void tc13_loadGame_unknownId() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int selected = manager.createSave(gameData(1, Area.OPEN_WORLD));

        // act
        boolean result = newFacade().loadGame(99);

        // assert
        assertFalse(result);
        assertEquals(0, world.calls);
        assertEquals(selected, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC14 - a save without the area is loaded with OPEN_WORLD")
    void tc14_loadGame_missingAreaUsesOpenWorld() {
        // arrange
        JsonObject data = gameData(2, Area.LABORATORY);
        data.remove("area");
        int id = DataManager.getInstance().createSave(data);

        // act
        boolean result = newFacade().loadGame(id);

        // assert
        assertTrue(result);
        assertEquals(Area.OPEN_WORLD, world.received.getArea());
        assertEquals(2, world.received.getCapitolo());
    }

    @Test
    @DisplayName("TC15 - a save with an unknown area is rejected and keeps the selection")
    void tc15_loadGame_unknownArea() {
        // arrange
        DataManager manager = DataManager.getInstance();
        JsonObject data = gameData(1, Area.OPEN_WORLD);
        data.addProperty("area", "UNKNOWN");
        int invalid = manager.createSave(data);
        int selected = manager.createSave(gameData(1, Area.OPEN_WORLD));

        // act
        boolean result = newFacade().loadGame(invalid);

        // assert
        assertFalse(result);
        assertEquals(0, world.calls);
        assertEquals(selected, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC16 - a save without game data is rejected and keeps the selection")
    void tc16_loadGame_missingGameData() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int empty = manager.createSave();
        int selected = manager.createSave(gameData(1, Area.OPEN_WORLD));

        // act
        boolean result = newFacade().loadGame(empty);

        // assert
        assertFalse(result);
        assertEquals(0, world.calls);
        assertEquals(selected, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC17 - if selecting the save fails, loadGame(id) returns false and the world is not started")
    void tc17_loadGame_selectionFails() throws Exception {
        // arrange: the temporary path is a non-empty directory, so the save cannot be written
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave(gameData(1, Area.OPEN_WORLD));
        int selected = manager.createSave(gameData(1, Area.OPEN_WORLD));
        Path temp = Files.createDirectory(saveDir.resolve("save_" + id + ".json.tmp"));
        Files.writeString(temp.resolve("blocker.txt"), "x");

        // act
        boolean result = newFacade().loadGame(id);

        // assert
        assertFalse(result);
        assertEquals(0, world.calls);
        assertEquals(selected, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC18 - continueGame() with an invalid save returns false and keeps the selection")
    void tc18_continueGame_invalidSave() throws Exception {
        // arrange
        DataManager before = DataManager.getInstance();
        before.createSave(gameData(1, Area.OPEN_WORLD));
        int invalid = before.createSave();
        DataManager manager = restart();
        JsonObject fileBefore = readFile(invalid);

        // act
        boolean result = newFacade().continueGame();

        // assert
        assertFalse(result);
        assertEquals(0, world.calls);
        assertEquals(-1, manager.getCurrentSave());
        assertEquals(fileBefore, readFile(invalid));
    }

    // ---------- Collected objects and list of saves ----------

    @Test
    @DisplayName("TC19 - loadGame(id) loads an old save, without collected objects and date")
    void tc19_loadGame_oldSave() throws Exception {
        // arrange
        JsonObject data = gameData(2, Area.LABORATORY);
        data.remove("raccolti");
        data.addProperty("id", 0);
        data.addProperty("lastUsed", 0);
        Files.writeString(saveDir.resolve("save_0.json"), data.toString());
        restart();

        // act
        boolean result = newFacade().loadGame(0);

        // assert
        assertTrue(result);
        assertEquals(1, world.calls);
        assertEquals(Area.LABORATORY, world.received.getArea());
        assertEquals(List.of(), world.received.getRaccolti());
    }

    @Test
    @DisplayName("TC20 - loadGame(id) passes the collected objects to the world")
    void tc20_loadGame_passesCollectedObjects() {
        // arrange
        GameState state = new GameState.Builder().raccolti(List.of("OPEN_WORLD/case_1")).build();
        int id = DataManager.getInstance().createSave(new Gson().toJsonTree(state).getAsJsonObject());

        // act
        boolean result = newFacade().loadGame(id);

        // assert
        assertTrue(result);
        assertEquals(List.of("OPEN_WORLD/case_1"), world.received.getRaccolti());
    }

    @Test
    @DisplayName("TC21 - listSaves() returns the saves without starting or selecting anything")
    void tc21_listSaves_returnsSaves() {
        // arrange
        DataManager before = DataManager.getInstance();
        int first = before.createSave(gameData(1, Area.OPEN_WORLD));
        int second = before.createSave(gameData(1, Area.LABORATORY));
        DataManager manager = restart();

        // act
        List<SaveInfo> saves = newFacade().listSaves();

        // assert
        assertEquals(List.of(second, first), saves.stream().map(SaveInfo::id).toList());
        assertEquals(0, world.calls);
        assertEquals(-1, manager.getCurrentSave());
    }
}
