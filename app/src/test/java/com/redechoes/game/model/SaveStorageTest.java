package com.redechoes.game.model;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.jme3.math.Vector3f;
import com.redechoes.memory.datamanager.DataManager;
import com.redechoes.memory.datamanager.PendingSave;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class SaveStorageTest {

    private static final String DATE = "2026-12-24T17:16:00Z";

    @TempDir
    Path saveDir;

    private DataManager manager;
    private SaveStorage storage;

    @BeforeEach
    void setUp() {
        restart();
    }

    private void restart() {
        DataManager.reset();
        DataManager.setSaveDirectory(saveDir);
        manager = DataManager.getInstance();
        storage = new SaveStorage(manager);
    }

    private static GameState sampleState() {
        return new GameState.Builder()
                .posizione(new Vector3f(1.5f, 0f, -2f))
                .inventario(List.of("scanner"))
                .capitolo(2)
                .indizi(List.of("recording"))
                .area(Area.LABORATORY)
                .raccolti(List.of("OPEN_WORLD/case_1", "LABORATORY/desk_1"))
                .build();
    }

    private static JsonObject json(GameState state) {
        return new Gson().toJsonTree(state).getAsJsonObject();
    }

    /** Writes a save file by hand; the DataManager reads it after a restart. */
    private void writeSaveFile(int id, int lastUsed, JsonObject data) throws Exception {
        data.addProperty("id", id);
        data.addProperty("lastUsed", lastUsed);
        Files.writeString(saveDir.resolve("save_" + id + ".json"), data.toString());
    }

    private static JsonObject dated(Area area, String savedAt) {
        JsonObject data = json(new GameState.Builder().area(area).build());
        data.addProperty("savedAt", savedAt);
        return data;
    }

    private static void assertSameState(GameState expected, GameState actual) {
        assertEquals(json(expected), json(actual));
    }

    @Test
    @DisplayName("TC01 - a created save is read back unchanged, also after a restart")
    void tc01_create_isReadBack() {
        // act
        boolean result = storage.create(sampleState());
        int id = manager.getCurrentSave();
        restart();

        // assert
        assertTrue(result);
        assertSameState(sampleState(), storage.read(id));
        assertEquals(List.of("OPEN_WORLD/case_1", "LABORATORY/desk_1"), storage.read(id).getRaccolti());
    }

    @Test
    @DisplayName("TC02 - an old save without collected objects is read with an empty list")
    void tc02_read_oldSave() throws Exception {
        // arrange
        JsonObject data = json(sampleState());
        data.remove("raccolti");
        writeSaveFile(0, 0, data);
        restart();

        // act
        GameState state = storage.read(0);

        // assert
        assertEquals(List.of(), state.getRaccolti());
        assertEquals(2, state.getCapitolo());
        assertEquals(List.of("scanner"), state.getInventario());
        assertEquals(Area.LABORATORY, state.getArea());
    }

    @Test
    @DisplayName("TC03 - a save with invalid collected objects is rejected")
    void tc03_read_invalidCollectedObjects() {
        // arrange
        JsonArray withNull = new JsonArray();
        withNull.add(JsonNull.INSTANCE);
        List<JsonElement> invalidValues = List.of(JsonNull.INSTANCE, withNull, new JsonPrimitive("case_1"));

        for (JsonElement value : invalidValues) {
            JsonObject data = json(sampleState());
            data.add("raccolti", value);
            int id = manager.createSave(data);

            // act + assert
            assertThrows(IllegalArgumentException.class, () -> storage.read(id), "raccolti: " + value);
        }
    }

    @Test
    @DisplayName("TC04 - list returns id, area and date, starting from the last used save")
    void tc04_list_returnsSavesByLastUse() throws Exception {
        // arrange: the save with the most recent date is not the last used
        writeSaveFile(0, 1, dated(Area.OPEN_WORLD, "2026-12-25T10:00:00Z"));
        writeSaveFile(1, 2, dated(Area.LABORATORY, DATE));
        restart();

        // act
        List<SaveInfo> saves = storage.list();

        // assert
        assertEquals(List.of(
                new SaveInfo(1, Area.LABORATORY, Optional.of(Instant.parse(DATE))),
                new SaveInfo(0, Area.OPEN_WORLD, Optional.of(Instant.parse("2026-12-25T10:00:00Z")))), saves);
    }

    @Test
    @DisplayName("TC05 - list skips invalid saves and accepts the ones without a readable date")
    void tc05_list_skipsInvalidSaves() throws Exception {
        // arrange
        JsonObject noDate = json(sampleState());
        writeSaveFile(0, 4, noDate);
        writeSaveFile(1, 3, dated(Area.OPEN_WORLD, "yesterday"));
        writeSaveFile(2, 2, new JsonObject());
        writeSaveFile(3, 1, dated(Area.OPEN_WORLD, DATE));
        restart();

        // act
        List<SaveInfo> saves = storage.list();

        // assert
        assertEquals(List.of(
                new SaveInfo(0, Area.LABORATORY, Optional.empty()),
                new SaveInfo(1, Area.OPEN_WORLD, Optional.empty()),
                new SaveInfo(3, Area.OPEN_WORLD, Optional.of(Instant.parse(DATE)))), saves);
    }

    @Test
    @DisplayName("TC06 - overwrite and complete replace the current save and leave the others unchanged")
    void tc06_overwrite_replacesCurrentSave() {
        // arrange
        GameState other = new GameState.Builder().capitolo(5).build();
        storage.create(other);
        int otherId = manager.getCurrentSave();
        storage.create(new GameState.Builder().build());
        int id = manager.getCurrentSave();

        // act
        PendingSave save = storage.overwrite(sampleState(), Runnable::run);
        boolean result = storage.complete(save);

        // assert
        assertTrue(result);
        assertEquals(2, manager.getSaveCount());
        assertSameState(sampleState(), storage.read(id));
        assertSameState(other, storage.read(otherId));
    }
}
