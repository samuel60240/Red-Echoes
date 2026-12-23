package com.redechoes.memory.datamanager;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


public class DataManagerTest {



    @TempDir
    Path saveDir;


    @BeforeEach
    void setUp() {
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
    }

    
    // ---------- Singleton ----------

    @Test
    @DisplayName("TC01 - getInstance always returns the same instance")
    void tc01_getInstance_alwaysReturnsSameInstance() {
        // act
        DataManager first = DataManager.getInstance();
        DataManager second = DataManager.getInstance();

        // assert
        assertSame(first, second);
    }

    @Test
    @DisplayName("TC02 - getInstance never returns null")
    void tc02_getInstance_isNotNull() {
        // act
        DataManager manager = DataManager.getInstance();

        // assert
        assertNotNull(manager);
    }

    // ---------- Initial state ----------

    @Test
    @DisplayName("TC03 - there are no saves when the save directory is empty")
    void tc03_noSavesOnEmptyDirectory() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // assert
        assertEquals(0, manager.getSaveCount());
        assertTrue(manager.listSaves().isEmpty());
    }

    @Test
    @DisplayName("TC04 - exists is false for ids that were never created")
    void tc04_exists_falseForUnknownIds() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // assert
        assertFalse(manager.exists(-1));
        assertFalse(manager.exists(0));
    }

    @Test
    @DisplayName("TC05 - no save is selected at startup")
    void tc05_getCurrentSave_isMinusOneAtStartup() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // assert
        // by convention -1 means no save selected
        assertEquals(-1, manager.getCurrentSave());
    }

    // ---------- createSave ----------

    @Test
    @DisplayName("TC06 - createSave adds a new save")
    void tc06_createSave_addsNewSave() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act
        int id = manager.createSave();

        // assert
        assertTrue(manager.exists(id));
        assertEquals(1, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC07 - two createSave calls create two distinct saves")
    void tc07_createSave_twiceCreatesDistinctSaves() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act
        int first = manager.createSave();
        int second = manager.createSave();

        // assert
        assertNotEquals(first, second);
        assertEquals(2, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC08 - createSave selects the new save")
    void tc08_createSave_selectsNewSave() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act
        int id = manager.createSave();

        // assert
        assertEquals(id, manager.getCurrentSave());
    }

    // ---------- selectSave ----------

    @Test
    @DisplayName("TC09 - selectSave sets the current save")
    void tc09_selectSave_setsCurrentSave() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int first = manager.createSave();
        manager.createSave();

        // act
        manager.selectSave(first);

        // assert
        assertEquals(first, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC10 - selectSave rejects unknown ids and keeps the current one")
    void tc10_selectSave_throwsOnUnknownIdAndKeepsCurrent() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave();

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> manager.selectSave(-1));
        assertThrows(IllegalArgumentException.class, () -> manager.selectSave(id + 1));
        assertEquals(id, manager.getCurrentSave());
    }

    // ---------- overwriteSave ----------

    @Test
    @DisplayName("TC11 - overwriteSave without a selected save is rejected")
    void tc11_overwriteSave_throwsWhenNoSaveSelected() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act + assert
        assertThrows(IllegalStateException.class, manager::overwriteSave);
        assertEquals(0, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC12 - overwriteSave does not create a new save")
    void tc12_overwriteSave_keepsSaveCount() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave();

        // act
        manager.overwriteSave();

        // assert
        assertEquals(1, manager.getSaveCount());
        assertTrue(manager.exists(id));
        assertEquals(id, manager.getCurrentSave());
    }

    // ---------- deleteSave ----------

    @Test
    @DisplayName("TC13 - deleteSave removes an existing save")
    void tc13_deleteSave_removesExistingSave() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave();

        // act
        manager.deleteSave(id);

        // assert
        assertFalse(manager.exists(id));
        assertEquals(0, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC14 - deleteSave rejects unknown ids")
    void tc14_deleteSave_throwsOnUnknownId() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave();

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> manager.deleteSave(-1));
        assertThrows(IllegalArgumentException.class, () -> manager.deleteSave(id + 1));
        assertEquals(1, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC15 - deleting the current save deselects it")
    void tc15_deleteSave_onCurrentSaveDeselectsIt() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave();

        // act
        manager.deleteSave(id);

        // assert
        assertEquals(-1, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC16 - ids of deleted saves are not reused")
    void tc16_createSave_doesNotReuseDeletedIds() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int deleted = manager.createSave();
        manager.deleteSave(deleted);

        // act
        int created = manager.createSave();

        // assert
        assertNotEquals(deleted, created);
    }

    // ---------- loadLastSave ----------

    @Test
    @DisplayName("TC17 - loadLastSave selects the most recently created save")
    void tc17_loadLastSave_selectsMostRecentlyCreated() {
        // arrange
        DataManager.getInstance().createSave();
        int last = DataManager.getInstance().createSave();
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        DataManager manager = DataManager.getInstance();

        // act
        manager.loadLastSave();

        // assert
        assertEquals(last, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC18 - loadLastSave selects the most recently overwritten save")
    void tc18_loadLastSave_selectsMostRecentlyOverwritten() {
        // arrange
        DataManager before = DataManager.getInstance();
        int first = before.createSave();
        before.createSave();
        before.selectSave(first);
        before.overwriteSave();
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        DataManager manager = DataManager.getInstance();

        // act
        manager.loadLastSave();

        // assert
        assertEquals(first, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC19 - loadLastSave with no saves has no effect")
    void tc19_loadLastSave_withNoSavesDoesNothing() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act + assert
        assertDoesNotThrow(manager::loadLastSave);
        assertEquals(-1, manager.getCurrentSave());
    }

    // ---------- Persistence ----------

    @Test
    @DisplayName("TC20 - saves survive a restart")
    void tc20_saves_surviveRestart() {
        // arrange
        int id = DataManager.getInstance().createSave();

        // act
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        DataManager manager = DataManager.getInstance();

        // assert
        assertTrue(manager.exists(id));
        assertEquals(1, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC21 - deletions survive a restart")
    void tc21_deletions_surviveRestart() {
        // arrange
        DataManager before = DataManager.getInstance();
        int id = before.createSave();
        before.deleteSave(id);

        // act
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        DataManager manager = DataManager.getInstance();

        // assert
        assertFalse(manager.exists(id));
        assertEquals(0, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC22 - ids are not reused after a restart")
    void tc22_createSave_doesNotReuseIdsAfterRestart() {
        // arrange
        int old = DataManager.getInstance().createSave();
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        DataManager manager = DataManager.getInstance();

        // act
        int created = manager.createSave();

        // assert
        assertNotEquals(old, created);
        assertEquals(2, manager.getSaveCount());
    }

    // ---------- Salvataggio con i dati della partita ----------

    private JsonObject sampleGameData() {
        JsonObject posizione = new JsonObject();
        posizione.addProperty("x", 0.0);
        posizione.addProperty("y", 0.0);
        posizione.addProperty("z", 0.0);

        JsonObject data = new JsonObject();
        data.add("posizione", posizione);
        data.add("inventario", new JsonArray());
        data.addProperty("capitolo", 1);
        data.add("indizi", new JsonArray());
        return data;
    }

    private JsonObject readSaveFile(int id) throws Exception {
        String content = Files.readString(saveDir.resolve("save_" + id + ".json"));
        return JsonParser.parseString(content).getAsJsonObject();
    }

    @Test
    @DisplayName("TC23 - createSave(data) writes the game data to the file")
    void tc23_createSaveWithData_writesGameDataToFile() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act
        int id = manager.createSave(sampleGameData());

        // assert
        JsonObject file = readSaveFile(id);
        assertEquals(id, file.get("id").getAsInt());
        assertTrue(file.has("lastUsed"));
        assertEquals(1, file.get("capitolo").getAsInt());
        assertEquals(0, file.getAsJsonArray("inventario").size());
        assertEquals(0, file.getAsJsonArray("indizi").size());
        assertEquals(0.0, file.getAsJsonObject("posizione").get("x").getAsDouble());
    }

    @Test
    @DisplayName("TC24 - selectSave after a restart keeps the game data")
    void tc24_selectSave_afterRestartKeepsGameData() throws Exception {
        // arrange
        int id = DataManager.getInstance().createSave(sampleGameData());
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        DataManager manager = DataManager.getInstance();

        // act
        manager.selectSave(id);

        // assert
        JsonObject file = readSaveFile(id);
        assertEquals(1, file.get("capitolo").getAsInt());
        assertTrue(file.has("posizione"));
        assertTrue(file.has("inventario"));
        assertTrue(file.has("indizi"));
    }

    @Test
    @DisplayName("TC25 - createSave(null) is rejected and creates no save")
    void tc25_createSaveWithNull_isRejected() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> manager.createSave(null));
        assertEquals(0, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC26 - changing the data after createSave does not change the save")
    void tc26_createSaveWithData_copiesTheData() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        JsonObject data = sampleGameData();
        int id = manager.createSave(data);

        // act
        data.addProperty("capitolo", 99);
        manager.selectSave(id);

        // assert
        assertEquals(1, readSaveFile(id).get("capitolo").getAsInt());
    }

    @Test
    @DisplayName("TC27 - id and lastUsed in the data are replaced by the DataManager")
    void tc27_createSaveWithData_assignsIdAndLastUsed() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        JsonObject data = sampleGameData();
        data.addProperty("id", 42);
        data.addProperty("lastUsed", 1000);

        // act
        int id = manager.createSave(data);

        // assert
        assertEquals(0, id);
        JsonObject file = readSaveFile(id);
        assertEquals(0, file.get("id").getAsInt());
        assertEquals(0, file.get("lastUsed").getAsInt());
    }
}
