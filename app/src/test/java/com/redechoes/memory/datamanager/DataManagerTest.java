package com.redechoes.memory.datamanager;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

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

    // ---------- Leftover temporary files ----------

    @Test
    @DisplayName("TC28 - a leftover temporary file is not loaded as a save")
    void tc28_leftoverTempFile_isNotLoaded() throws Exception {
        // arrange
        int id = DataManager.getInstance().createSave(sampleGameData());
        Files.writeString(saveDir.resolve("save_1.json.tmp"), "{\"id\":1,\"lastUsed\":5}");

        // act
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        DataManager manager = DataManager.getInstance();

        // assert
        assertTrue(manager.exists(id));
        assertFalse(manager.exists(1));
        assertEquals(1, manager.getSaveCount());
    }

    // ---------- Reading and updating the game data ----------

    private JsonObject gameDataWithChapter(int chapter) {
        JsonObject data = sampleGameData();
        data.addProperty("capitolo", chapter);
        return data;
    }

    @Test
    @DisplayName("TC29 - getSaveData returns the game data, also after a restart")
    void tc29_getSaveData_returnsGameData() {
        // arrange
        int id = DataManager.getInstance().createSave(gameDataWithChapter(3));

        // act
        JsonObject before = DataManager.getInstance().getSaveData(id);
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        JsonObject after = DataManager.getInstance().getSaveData(id);

        // assert
        assertEquals(3, before.get("capitolo").getAsInt());
        assertEquals(before, after);
    }

    @Test
    @DisplayName("TC30 - changing the data returned by getSaveData does not change the save")
    void tc30_getSaveData_returnsCopy() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave(gameDataWithChapter(3));

        // act
        manager.getSaveData(id).addProperty("capitolo", 99);

        // assert
        assertEquals(3, manager.getSaveData(id).get("capitolo").getAsInt());
    }

    @Test
    @DisplayName("TC31 - getSaveData rejects unknown ids")
    void tc31_getSaveData_rejectsUnknownId() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> manager.getSaveData(99));
    }

    @Test
    @DisplayName("TC32 - overwriteSave(data) writes the new data to the current save")
    void tc32_overwriteSaveWithData_updatesCurrentSave() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave(gameDataWithChapter(1));

        // act
        manager.overwriteSave(gameDataWithChapter(2));

        // assert
        assertEquals(2, readSaveFile(id).get("capitolo").getAsInt());
        assertEquals(2, manager.getSaveData(id).get("capitolo").getAsInt());
        assertEquals(id, manager.getCurrentSave());
        assertEquals(1, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC33 - overwriteSave(data) ignores id and lastUsed in the data")
    void tc33_overwriteSaveWithData_assignsIdAndLastUsed() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave(sampleGameData());
        int lastUsedBefore = readSaveFile(id).get("lastUsed").getAsInt();
        JsonObject data = sampleGameData();
        data.addProperty("id", 42);
        data.addProperty("lastUsed", 1000);

        // act
        manager.overwriteSave(data);

        // assert
        JsonObject file = readSaveFile(id);
        assertEquals(id, file.get("id").getAsInt());
        assertEquals(lastUsedBefore + 1, file.get("lastUsed").getAsInt());
    }

    @Test
    @DisplayName("TC34 - overwriteSave(data) without a selected save is rejected")
    void tc34_overwriteSaveWithData_rejectedWithoutSelection() {
        // arrange
        DataManager manager = DataManager.getInstance();

        // act + assert
        assertThrows(IllegalStateException.class, () -> manager.overwriteSave(sampleGameData()));
        assertEquals(0, manager.getSaveCount());
    }

    @Test
    @DisplayName("TC35 - overwriteSave(null) is rejected and keeps the data")
    void tc35_overwriteSaveWithNull_isRejected() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave(gameDataWithChapter(3));

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> manager.overwriteSave(null));
        assertEquals(3, readSaveFile(id).get("capitolo").getAsInt());
    }

    @Test
    @DisplayName("TC36 - changing the data after overwriteSave does not change the save")
    void tc36_overwriteSaveWithData_copiesTheData() {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave(gameDataWithChapter(1));
        JsonObject data = gameDataWithChapter(2);
        manager.overwriteSave(data);

        // act
        data.addProperty("capitolo", 99);

        // assert
        assertEquals(2, manager.getSaveData(id).get("capitolo").getAsInt());
    }

    @Test
    @DisplayName("TC37 - findLastSave returns the last used save without selecting it")
    void tc37_findLastSave_doesNotSelect() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        int first = manager.createSave();
        int second = manager.createSave();
        manager.selectSave(first);
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        DataManager restarted = DataManager.getInstance();
        JsonObject firstFile = readSaveFile(first);
        JsonObject secondFile = readSaveFile(second);

        // act
        int found = restarted.findLastSave();

        // assert
        assertEquals(first, found);
        assertEquals(-1, restarted.getCurrentSave());
        assertEquals(firstFile, readSaveFile(first));
        assertEquals(secondFile, readSaveFile(second));
    }

    @Test
    @DisplayName("TC38 - findLastSave returns -1 when there are no saves")
    void tc38_findLastSave_withNoSaves() {
        // act
        int found = DataManager.getInstance().findLastSave();

        // assert
        assertEquals(-1, found);
    }

    // ---------- Date of the save ----------

    private static final String OLD_DATE = "2020-01-02T03:04:05Z";

    private DataManager restart() {
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        return DataManager.getInstance();
    }

    /** Writes a save file by hand; without a date it is like the files created before savedAt existed. */
    private void writeSaveFile(int id, int lastUsed, String savedAt) throws Exception {
        JsonObject data = sampleGameData();
        data.addProperty("id", id);
        data.addProperty("lastUsed", lastUsed);
        if (savedAt != null) {
            data.addProperty("savedAt", savedAt);
        }
        Files.writeString(saveDir.resolve("save_" + id + ".json"), data.toString());
    }

    /** The date is read as UTC and must be the current time. */
    private void assertSavedNow(Instant before, int id) throws Exception {
        String savedAt = readSaveFile(id).get("savedAt").getAsString();
        assertTrue(savedAt.endsWith("Z"), savedAt);
        Instant date = Instant.parse(savedAt);
        assertFalse(date.isBefore(before.truncatedTo(ChronoUnit.SECONDS)), savedAt);
        assertFalse(date.isAfter(Instant.now()), savedAt);
    }

    @Test
    @DisplayName("TC39 - createSave and overwriteSave write the date of the save in UTC")
    void tc39_savedAt_isWrittenWhenSaving() throws Exception {
        // arrange
        writeSaveFile(0, 0, OLD_DATE);
        DataManager manager = restart();
        manager.selectSave(0);
        Instant before = Instant.now();

        // act
        manager.overwriteSave(sampleGameData());
        int created = manager.createSave(sampleGameData());

        // assert
        assertSavedNow(before, 0);
        assertSavedNow(before, created);
    }

    @Test
    @DisplayName("TC40 - selectSave does not change the date and does not add it to old saves")
    void tc40_selectSave_keepsSavedAt() throws Exception {
        // arrange
        writeSaveFile(0, 0, OLD_DATE);
        writeSaveFile(1, 1, null);
        DataManager manager = restart();

        // act
        manager.selectSave(0);
        manager.selectSave(1);

        // assert: both were selected, because lastUsed changed
        assertEquals(2, readSaveFile(0).get("lastUsed").getAsInt());
        assertEquals(3, readSaveFile(1).get("lastUsed").getAsInt());
        assertEquals(OLD_DATE, readSaveFile(0).get("savedAt").getAsString());
        assertFalse(readSaveFile(1).has("savedAt"));
    }

    @Test
    @DisplayName("TC41 - savedAt in the data is replaced by the DataManager")
    void tc41_savedAtInData_isReplaced() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        JsonObject data = sampleGameData();
        data.addProperty("savedAt", OLD_DATE);
        Instant before = Instant.now();

        // act + assert
        int id = manager.createSave(data);
        assertSavedNow(before, id);

        manager.overwriteSave(data);
        assertSavedNow(before, id);
    }

    // ---------- Writing the file in another thread ----------

    private static void runInOtherThread(Runnable task) throws InterruptedException {
        Thread thread = new Thread(task, "test-file-writer");
        thread.start();
        thread.join(5000);
        assertFalse(thread.isAlive(), "the write did not finish");
    }

    /** Makes every write of this save fail: its temporary path is a non-empty directory. */
    private Path blockWrites(int id) throws Exception {
        Path temp = Files.createDirectory(saveDir.resolve("save_" + id + ".json.tmp"));
        return Files.writeString(temp.resolve("blocker.txt"), "x");
    }

    @Test
    @DisplayName("TC42 - only the file is written in the other thread, the data changes with completeSave")
    void tc42_overwriteInOtherThread_onlyWritesTheFile() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave(gameDataWithChapter(1));
        JsonObject fileBefore = readSaveFile(id);
        JsonObject memoryBefore = manager.getSaveData(id);
        JsonObject data = gameDataWithChapter(2);
        List<Runnable> tasks = new ArrayList<>();

        // act + assert: nothing is written in the thread of the caller
        PendingSave save = manager.overwriteSave(data, tasks::add);
        data.addProperty("capitolo", 99);
        assertEquals(1, tasks.size());
        assertFalse(save.isDone());
        assertEquals(fileBefore, readSaveFile(id));
        assertThrows(IllegalStateException.class, () -> manager.completeSave(save));

        // the other thread writes the file, but does not touch the data in memory
        runInOtherThread(tasks.get(0));
        assertTrue(save.isDone());
        assertEquals(2, readSaveFile(id).get("capitolo").getAsInt());
        assertEquals(memoryBefore, manager.getSaveData(id));

        // completeSave, in the thread of the caller, updates the data in memory
        assertTrue(manager.completeSave(save));
        assertEquals(readSaveFile(id), manager.getSaveData(id));
        assertEquals(id, manager.getCurrentSave());
    }

    @Test
    @DisplayName("TC43 - if the write in the other thread fails, file and data stay as they were")
    void tc43_overwriteInOtherThread_writeFails() throws Exception {
        // arrange
        DataManager manager = DataManager.getInstance();
        int id = manager.createSave(gameDataWithChapter(1));
        JsonObject fileBefore = readSaveFile(id);
        Path blocker = blockWrites(id);
        List<Runnable> tasks = new ArrayList<>();

        // act
        PendingSave save = manager.overwriteSave(gameDataWithChapter(2), tasks::add);
        runInOtherThread(tasks.get(0));

        // assert
        assertTrue(save.isDone());
        assertFalse(manager.completeSave(save));
        assertEquals(fileBefore, readSaveFile(id));
        assertEquals(fileBefore, manager.getSaveData(id));

        // the next save works again
        Files.delete(blocker);
        Files.delete(blocker.getParent());
        PendingSave next = manager.overwriteSave(gameDataWithChapter(3), Runnable::run);
        assertTrue(manager.completeSave(next));
        assertEquals(3, readSaveFile(id).get("capitolo").getAsInt());
    }

    @Test
    @DisplayName("TC44 - listSavesByLastUse follows lastUsed, not the date")
    void tc44_listSavesByLastUse_followsLastUsed() throws Exception {
        // arrange: the most recent date belongs to the save used first
        writeSaveFile(0, 1, "2026-03-03T00:00:00Z");
        writeSaveFile(1, 3, "2026-01-01T00:00:00Z");
        writeSaveFile(2, 2, null);
        DataManager manager = restart();

        // act + assert
        assertEquals(List.of(1, 2, 0), manager.listSavesByLastUse());

        manager.selectSave(0);
        assertEquals(List.of(0, 1, 2), manager.listSavesByLastUse());
    }

    @Test
    @DisplayName("TC45 - overwriting in another thread is rejected without a selected save or without data")
    void tc45_overwriteInOtherThread_rejectsInvalidCalls() {
        // arrange
        DataManager manager = DataManager.getInstance();
        List<Runnable> tasks = new ArrayList<>();

        // act + assert
        assertThrows(IllegalStateException.class, () -> manager.overwriteSave(sampleGameData(), tasks::add));

        manager.createSave(sampleGameData());
        assertThrows(IllegalArgumentException.class, () -> manager.overwriteSave(null, tasks::add));
        assertEquals(List.of(), tasks);
    }
}
